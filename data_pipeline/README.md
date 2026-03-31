# 🔄 Phân hệ Tiền xử lý & Luồng Dữ liệu (Data Pipeline)

Đây là phân hệ cốt lõi đảm nhiệm khâu chuẩn bị nguyên liệu cho mô hình Học máy. Phân hệ này chứa các kịch bản (scripts) và Notebook dùng để thu thập dữ liệu thô, làm sạch, và trích xuất đặc trưng (Feature Engineering) trước khi đưa vào huấn luyện mô hình dự báo PM2.5.

## 🛠 Công nghệ & Thư viện sử dụng

- **Ngôn ngữ:** Python 3.10+
- **Xử lý dữ liệu:** Pandas, NumPy
- **Tiền xử lý & Chuẩn hóa:** Scikit-learn (MinMaxScaler/StandardScaler, SimpleImputer)
- **Trực quan hóa (EDA):** Matplotlib, Seaborn
- **Môi trường:** Jupyter Notebook (`.ipynb`) / Python Scripts (`.py`)

## 📊 Các bước Tiền xử lý Dữ liệu (Data Preprocessing Steps)

Phân hệ này giải quyết các bài toán dữ liệu sau:

1. **Data Ingestion (Thu thập):**  
   Viết script gọi API Open-Meteo để cào dữ liệu lịch sử về thời tiết (nhiệt độ, lượng mưa, sức gió) và nồng độ PM2.5 tại Hà Nội.

2. **Data Cleaning (Làm sạch):**
   - Xử lý các giá trị bị thiếu (Missing values - NaN) bằng nội suy (Interpolation) hoặc điền trung bình/trung vị.
   - Chuẩn hóa định dạng thời gian về múi giờ `Asia/Bangkok`.

3. **Feature Engineering (Trích xuất đặc trưng):**
   - Chuyển dữ liệu PM2.5 từ giờ → ngày (Daily Average).
   - Tạo biến trễ: `pm25_lag_1`, `pm25_lag_2`.
   - Tạo biến rolling: `pm25_rolling_3_days`.

4. **Data Transformation (Biến đổi):**  
   Chuẩn hóa thang đo (Scaling) giúp mô hình LightGBM học hiệu quả hơn.

## 🚀 Hướng dẫn sử dụng (Local Dev)

### **Bước 1: Cài đặt thư viện**

```bash
pip install -r requirements.txt
```

### **Bước 2: Chạy quá trình EDA và Build Model**

**Dùng Jupyter Notebook:**

```bash
jupyter notebook
```

**Chạy pipeline bằng script:**

```bash
python preprocess_data.py
python train_model.py
```

## 📁 Cấu trúc thư mục (Tham khảo)

- `data/raw/`: Dữ liệu thô từ API
- `data/processed/`: Dữ liệu đã xử lý
- `notebooks/`: File phân tích EDA (`.ipynb`)
- `scripts/`: Code pipeline tự động
