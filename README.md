# 🌫️ Hệ thống Dự báo Bụi mịn PM2.5 (AQI) tại Hà Nội

Hệ thống ứng dụng **Học máy (Machine Learning)** để thu thập dữ liệu thời tiết theo thời gian thực và dự báo nồng độ bụi mịn PM2.5 tại Hà Nội theo phương pháp cuốn chiếu (**Autoregressive**) cho 1 đến 7 ngày tới.

Dự án được xây dựng theo kiến trúc **Microservices**, bao gồm:

- Một mô hình AI độc lập
- Một Backend xử lý logic & tích hợp dữ liệu
- Một Frontend hiển thị Dashboard trực quan

**Tác giả:** Nguyễn Hai - Nguyễn Linh - Sinh viên chuyên ngành Trí tuệ Nhân tạo & Khoa học Dữ liệu (AI&DS)

---

## 🏗️ Kiến trúc Hệ thống & Luồng Dữ liệu (Data Flow)

Hệ thống hoạt động theo mô hình **BFF (Backend For Frontend)** với luồng xử lý khép kín:

1. **Data Ingestion**  
   Spring Boot gọi API từ Open-Meteo để cào dữ liệu:
   - Thời tiết (theo ngày)
   - PM2.5 (theo giờ) của 7 ngày quá khứ

2. **Data Preprocessing**
   - Xử lý ngoại lệ
   - Tính toán trung bình cộng (HashMap)
   - Gộp dữ liệu giờ → ngày

3. **AI Forecasting**
   - Gửi dữ liệu sạch sang Trạm AI (FastAPI)
   - Mô hình **LightGBM** sử dụng **Lag Features** để dự báo

4. **Data Aggregation & Storage**
   - Spring Boot nhận kết quả từ AI
   - Gộp với dữ liệu thời tiết
   - Lưu vào **PostgreSQL**
   - Trả về JSON cho Frontend

5. **Visualization**
   - **ReactJS** hiển thị:
     - Biểu đồ xu hướng
     - Thẻ cảnh báo sức khỏe

---

## 💻 Công nghệ Sử dụng (Tech Stack)

### 🤖 AI / Machine Learning

- Python 3.10
- FastAPI
- LightGBM
- Pandas

### ⚙️ Backend

- Java 17
- Spring Boot 3.x
- Spring Data JPA
- Lombok

### 🎨 Frontend

- React.js
- Vite
- Tailwind CSS v4
- Recharts
- Lucide Icons

### 🗄️ Database & Infrastructure

- PostgreSQL 16
- pgAdmin4
- Docker
- Docker Compose

---

## 🚀 Hướng dẫn Cài đặt & Khởi chạy

Dự án đã được đóng gói hoàn toàn bằng Docker.

### 1. Yêu cầu hệ thống

- Cài đặt Docker Desktop
- Các port sau không bị chiếm:
  - 80, 8000, 8080, 5050, 5432

---

### 2. Các bước khởi chạy

#### 🔐 Bước 1: Thiết lập biến môi trường

Tạo file `.env` tại thư mục gốc:

```
DB_PASSWORD=thanhhai_pro_123
```

---

#### 🐳 Bước 2: Khởi động hệ thống

```
docker compose up --build -d
```

---

#### 🌐 Bước 3: Truy cập ứng dụng

- Dashboard (Frontend): http://localhost
- API Backend: http://localhost:8080/api/v1/predictions/auto?days=3
- pgAdmin: http://localhost:5050
  - Email: admin@admin.com
  - Password: root

---

## 🛑 Dừng hệ thống

```
docker compose down
```

---

## 👨‍💻 Cẩm nang Phát triển (Developer Guide)

### 1. Backend (Spring Boot)

```
cd backend_service/pm25-backend
mvn clean package -DskipTests
```

---

### 2. Frontend (React)

```
cd frontend/pm25-frontend
npm run dev
```

---

### 3. Debug bằng Log Docker

```
docker logs pm25_ai_service
docker logs pm25_backend_service
```

---

## 📄 Bản quyền

© 2026 Thanh Hai  
Dự án phục vụ học phần **Tiền xử lý dữ liệu & AI**
