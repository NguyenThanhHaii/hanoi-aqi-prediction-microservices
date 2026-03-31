# 🎨 Giao diện Người dùng (React Frontend)

Đây là phân hệ hiển thị (Dashboard) của hệ thống dự báo chất lượng không khí PM2.5. Giao diện được thiết kế dưới dạng Single Page Application (SPA), làm nhiệm vụ gọi API từ Backend, xử lý luồng dữ liệu JSON và vẽ các biểu đồ xu hướng, thẻ thời tiết, cũng như hiển thị cảnh báo mức độ ô nhiễm một cách trực quan.

## 🛠 Công nghệ sử dụng

- **Core Framework:** React.js, Vite (cho tốc độ build siêu tốc)
- **Thiết kế giao diện (Styling):** Tailwind CSS v4
- **Trực quan hóa dữ liệu (Data Visualization):** Recharts
- **Kết nối HTTP:** Axios
- **Bộ Icon:** Lucide-react

## 🚀 Hướng dẫn chạy trên môi trường Dev (Local)

Để chạy độc lập giao diện này trên máy cá nhân để chỉnh sửa CSS hoặc Code logic, hãy thực hiện các bước sau:

### **Bước 1: Cài đặt các thư viện (Dependencies)**

Mở Terminal tại thư mục `pm25-frontend` và chạy lệnh:

```bash
npm install
```

### **Bước 2: Khởi chạy Server Phát triển (Dev Server)**

```bash
npm run dev
```

### **Bước 3: Trải nghiệm giao diện**

Mở trình duyệt web và truy cập vào đường link hiển thị trên Terminal (thường là http://localhost:5173).

> ⚠️ **Lưu ý:** Giao diện sẽ chỉ hiển thị được biểu đồ nếu Trạm Backend Spring Boot đang được bật và chạy ở cổng `8080`.

---

## 🐳 Hướng dẫn Đóng gói Docker (Production)

Khi đưa lên môi trường thực tế (Production) thông qua `docker-compose.yml`, ứng dụng Frontend này sẽ trải qua 2 giai đoạn (Multi-stage build):

- **Build:** Vite nén toàn bộ mã nguồn React thành các file tĩnh (HTML/CSS/JS siêu nhẹ) vào thư mục `dist`.
- **Serve:** Sử dụng máy chủ Nginx (alpine) để phân phối các file tĩnh này ra cổng `80`.
