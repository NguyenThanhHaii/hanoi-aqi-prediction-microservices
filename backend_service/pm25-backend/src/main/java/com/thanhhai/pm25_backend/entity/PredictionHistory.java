package com.thanhhai.pm25_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity // Báo cho Hibernate biết đây là một Bảng trong Database
@Table(name = "prediction_history") // Đặt tên bảng
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionHistory {

    @Id // Khóa chính (Primary Key)
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Tự động tăng (Auto Increment)
    private Long id;

    @Column(name = "target_date", nullable = false, unique = true)
    private LocalDate targetDate; // Ngày được dự báo (Mỗi ngày chỉ lưu 1 bản ghi mới nhất)

    @Column(name = "predicted_pm25")
    private Double predictedPm25; // Nồng độ AI phán đoán

    @Column(name = "actual_pm25")
    private Double actualPm25; // Nồng độ thực tế (Sẽ được update sau khi ngày đó trôi qua)

    @Column(name = "aqi_category")
    private String aqiCategory; // Nhãn cảnh báo (Tốt, Kém, Xấu...)

    @Column(name = "created_at")
    private LocalDateTime createdAt; // Thời điểm hệ thống thực hiện lưu bản ghi này

    // Hàm này tự động chạy ngay trước khi lưu vào DB lần đầu tiên
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}