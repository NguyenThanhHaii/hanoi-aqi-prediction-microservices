import pandas as pd
import numpy as np
import joblib
import os
from schemas import PredictionRequest

class DataProcessor:
    def __init__(self, scaler_path='models/feature_scaler.pkl'):
        if not os.path.exists(scaler_path):
            raise FileNotFoundError(f"❌ Không tìm thấy {scaler_path}")
        self.scaler = joblib.load(scaler_path)
        self.expected_columns = self.scaler.feature_names_in_

    def _get_season(self, month):
        if month in [2, 3, 4]: return 1
        elif month in [5, 6, 7]: return 2
        elif month in [8, 9, 10]: return 3
        else: return 4

    def init_dataframe(self, request_data: PredictionRequest):
        """Khởi tạo DataFrame gốc từ JSON"""
        df = pd.DataFrame([item.dict() for item in request_data.historical_data])
        df['date'] = pd.to_datetime(df['date'])
        df = df.set_index('date').sort_index()
        return df

    def engineer_features(self, df: pd.DataFrame):
        """Tính toán đặc trưng (Hàm này sẽ được gọi nhiều lần trong vòng lặp)"""
        df_feat = df.copy()
        
        df_feat['month'] = df_feat.index.month
        df_feat['season'] = df_feat['month'].apply(self._get_season)
        df_feat['temp_range'] = df_feat['temp_max'] - df_feat['temp_min']
        
        wind_dir_rad = np.deg2rad(df_feat['wind_direction_mean'])
        df_feat['wind_vector_U'] = df_feat['wind_speed_mean'] * np.sin(wind_dir_rad)
        df_feat['wind_vector_V'] = df_feat['wind_speed_mean'] * np.cos(wind_dir_rad)

        df_feat['pm25_lag_1'] = df_feat['pm25'].shift(1)
        df_feat['pm25_lag_2'] = df_feat['pm25'].shift(2)
        df_feat['pm25_lag_7'] = df_feat['pm25'].shift(7)
        
        df_feat['pm25_rolling_3'] = df_feat['pm25'].rolling(window=3).mean()
        df_feat['pm25_rolling_7'] = df_feat['pm25'].rolling(window=7).mean()
        
        df_feat['precip_lag_1'] = df_feat['precipitation_sum'].shift(1)
        
        return df_feat

    def get_scaled_features(self, df_feat: pd.DataFrame, target_date):
        """Rút trích 1 ngày cụ thể và đưa qua Scaler"""
        target_row = df_feat.loc[[target_date]]
        try:
            X_target = target_row[self.expected_columns]
        except KeyError as e:
            raise ValueError(f"Thiếu cột: {e}")
        
        return self.scaler.transform(X_target)