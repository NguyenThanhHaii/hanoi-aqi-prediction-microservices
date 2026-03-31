package com.thanhhai.pm25_backend.repository;

import com.thanhhai.pm25_backend.entity.PredictionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface PredictionHistoryRepository extends JpaRepository<PredictionHistory, Long> {

    // ĐIỀU KỲ DIỆU CỦA SPRING DATA JPA:
    // Bạn chỉ cần khai báo tên hàm theo đúng ngữ pháp tiếng Anh,
    // Spring sẽ tự động viết câu lệnh SQL "SELECT * FROM prediction_history WHERE target_date = ?"
    Optional<PredictionHistory> findByTargetDate(LocalDate targetDate);
}