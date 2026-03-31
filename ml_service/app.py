from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
import joblib
import os
import warnings
from schemas import PredictionRequest, PredictionResponse, DailyPrediction
from processor import DataProcessor

warnings.filterwarnings('ignore')

app = FastAPI(title="Hanoi PM2.5 API", description="Dự báo PM2.5 tại Hà Nội dựa trên dữ liệu lịch sử và mô hình LightGBM", version="1.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

model = joblib.load('models/lightgbm_pm25_model.pkl')
processor = DataProcessor(scaler_path='models/feature_scaler.pkl')

def get_aqi_warning(pm25_value: float):
    if pm25_value <= 25.0: return "Tốt (Xanh Lá)", "Không khí trong lành."
    elif pm25_value <= 50.0: return "Trung Bình (Vàng)", "Chất lượng chấp nhận được."
    elif pm25_value <= 80.0: return "Kém (Cam)", "Nhóm nhạy cảm hạn chế ra ngoài."
    elif pm25_value <= 150.0: return "Xấu (Đỏ)", "Khuyến cáo đeo khẩu trang chống bụi."
    elif pm25_value <= 250.0: return "Rất Xấu (Tím)", "Hạn chế tối đa ra ngoài."
    else: return "Nguy Hại (Nâu)", "Báo động: Tất cả ở trong nhà."

@app.post("/predict", response_model=PredictionResponse)
async def predict_pm25(request: PredictionRequest):
    try:
        # 1. Khởi tạo bảng dữ liệu
        df = processor.init_dataframe(request)
        
        # 2. Tìm TẤT CẢ các ngày bị thiếu pm25 (null) và xếp theo thứ tự thời gian
        dates_to_predict = df[df['pm25'].isna()].index.sort_values()
        
        if len(dates_to_predict) == 0:
            raise ValueError("Không có ngày nào có pm25=null để dự báo!")

        results = []
        
        # 3. VÒNG LẶP CUỐN CHIẾU THẦN THÁNH
        for target_date in dates_to_predict:
            
            # A. Tính lại Đặc trưng (Lúc này các ngày trước đó đã được lấp đầy bụi)
            df_feat = processor.engineer_features(df)
            
            # B. Rút trích đúng dòng của target_date
            X_scaled = processor.get_scaled_features(df_feat, target_date)
            
            # C. AI Dự đoán
            pred_value = round(float(model.predict(X_scaled)[0]), 2)
            
            # D. CHIÊU CUỐI: Gán kết quả ngược lại bảng df để làm vốn cho ngày hôm sau!
            df.loc[target_date, 'pm25'] = pred_value
            
            # E. Ghi nhận kết quả
            aqi, msg = get_aqi_warning(pred_value)
            results.append(DailyPrediction(
                target_date=target_date.date(),
                predicted_pm25=pred_value,
                aqi_category=aqi,
                warning_message=msg
            ))
            
        return PredictionResponse(predictions=results)

    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))