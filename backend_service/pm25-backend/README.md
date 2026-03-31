# ⚙️ Trạm Điều phối (Spring Boot Backend Service)

Đây là "trái tim" của hệ thống dự báo chất lượng không khí (AQI), hoạt động theo mô hình **BFF (Backend For Frontend)**. Service này chịu trách nhiệm:

1. Thu thập dữ liệu thời tiết và bụi mịn thực tế từ Open-Meteo API
2. Tiền xử lý dữ liệu (tính trung bình, gộp dữ liệu giờ → ngày)
3. Chuyển tiếp dữ liệu sạch sang Trạm ML (Machine Learning)
4. Lưu trữ lịch sử dự báo vào PostgreSQL và cung cấp API cho Frontend

---

## 🛠 Công nghệ sử dụng

- **Ngôn ngữ:** Java 17
- **Framework:** Spring Boot 3.x
- **Database & ORM:** PostgreSQL 16, Spring Data JPA, Hibernate
- **Công cụ:** Lombok, RestTemplate, Maven

---

## 🚀 Hướng dẫn chạy trên môi trường Dev (Local)

### 🗄️ Bước 1: Chuẩn bị Database

- Đảm bảo PostgreSQL chạy ở port `5432`
- Sửa file `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/pm25db
```

---

### ▶️ Bước 2: Chạy Spring Boot

```bash
mvn spring-boot:run
```

> Hoặc chạy trực tiếp file `Pm25BackendApplication.java` trong IDE

---

### 📦 Bước 3: Build để dùng với Docker

```bash
mvn clean package -DskipTests
```

> Sau đó chạy lại:
>
> ```bash
> docker compose up --build -d backend-service
> ```

---

## 📡 API chính

### 🔄 Dự báo tự động

```
GET /api/v1/predictions/auto?days={so_ngay}
```

- Mặc định: `days=3`
- Giá trị hợp lệ: `1`, `3`, `7`
