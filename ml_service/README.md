# 🧠 Trạm Dự báo Học máy (ML Service)

Service này đảm nhiệm vai trò cốt lõi trong việc tính toán và dự đoán. Nó nhận dữ liệu thời tiết và PM2.5 quá khứ từ Backend, sau đó đưa qua mô hình Học máy để nội suy và phóng chiếu nồng độ bụi PM2.5 cho các ngày tương lai.

---

## 🛠 Công nghệ sử dụng

- **Ngôn ngữ:** Python 3.10+
- **Web Framework:** FastAPI, Uvicorn
- **Thư viện AI/ML:** LightGBM, Pandas, Scikit-learn, Numpy

---

## 🚀 Hướng dẫn chạy trên môi trường Dev (Local)

Để chạy độc lập service này mà không cần Docker (phục vụ cho việc debug hoặc train lại model), hãy làm theo các bước sau:

---

### 🔧 Bước 1: Tạo và kích hoạt môi trường ảo

Mở Terminal tại thư mục `ml-service`:

```bash
python -m venv venv

# Windows
.\venv\Scripts\activate

# MacOS / Linux
source venv/bin/activate
```

---

### 📦 Bước 2: Cài đặt thư viện

```bash
pip install --no-cache-dir -r requirements.txt
```

---

### ▶️ Bước 3: Khởi chạy FastAPI

```bash
uvicorn app:app --reload --host 0.0.0.0 --port 8000
```

---

## 📚 Tài liệu kiểm thử API (Swagger UI)

Sau khi server chạy thành công, truy cập:

👉 http://localhost:8000/docs

Bạn có thể test API trực tiếp trên trình duyệt mà không cần Postman.
