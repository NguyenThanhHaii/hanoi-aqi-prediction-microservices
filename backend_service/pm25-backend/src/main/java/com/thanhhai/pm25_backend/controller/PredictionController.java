package com.thanhhai.pm25_backend.controller;

import com.thanhhai.pm25_backend.dto.ai.DailyPrediction;
import com.thanhhai.pm25_backend.dto.ai.DailyWeatherInput;
import com.thanhhai.pm25_backend.dto.ai.PredictionRequest;
import com.thanhhai.pm25_backend.dto.ai.PredictionResponse;
import com.thanhhai.pm25_backend.entity.PredictionHistory;
import com.thanhhai.pm25_backend.repository.PredictionHistoryRepository;
import com.thanhhai.pm25_backend.service.AiPredictionService;
import com.thanhhai.pm25_backend.service.OpenMeteoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/predictions")
@CrossOrigin(origins = "*")
@Slf4j
public class PredictionController {

    private final AiPredictionService aiPredictionService;
    private final OpenMeteoService openMeteoService;
    private final PredictionHistoryRepository historyRepository; // Thêm kho lưu trữ

    @Autowired
    public PredictionController(AiPredictionService aiPredictionService,
                                OpenMeteoService openMeteoService,
                                PredictionHistoryRepository historyRepository) {
        this.aiPredictionService = aiPredictionService;
        this.openMeteoService = openMeteoService;
        this.historyRepository = historyRepository;
    }

    @PostMapping("/manual")
    public ResponseEntity<PredictionResponse> getPredictionManual(@RequestBody PredictionRequest request) {
        return ResponseEntity.ok(aiPredictionService.fetchPredictionFromAi(request));
    }

    @GetMapping("/auto")
    public ResponseEntity<PredictionResponse> getPredictionAuto(@RequestParam(defaultValue = "3") int days) {
        log.info("\uD83D\uDD04 Bắt đầu chu trình Dự báo & Lưu trữ cho {} ngày...", days);

        try {
            // 1. Lấy thời tiết & Gọi AI
            List<DailyWeatherInput> weatherData = openMeteoService.fetchWeatherPipeline(days);
            PredictionResponse response = aiPredictionService.fetchPredictionFromAi(new PredictionRequest(weatherData));

            // GHÉP THỜI TIẾT VÀO DỰ BÁO
            for (DailyPrediction pred : response.getPredictions()) {
                weatherData.stream()
                        .filter(w -> w.getDate().equals(pred.getTarget_date()))
                        .findFirst()
                        .ifPresent(w -> {
                            pred.setTemp_max(w.getTemp_max());
                            pred.setTemp_min(w.getTemp_min());
                            pred.setWind_speed(w.getWind_speed_mean());
                            pred.setPrecipitation(w.getPrecipitation_sum());
                        });
            }

            // 2. LƯU VÀO DATABASE (Thuật toán Upsert)
            for (DailyPrediction daily : response.getPredictions()) {
                // Tìm trong DB xem ngày này đã có ai dự báo chưa
                PredictionHistory history = historyRepository.findByTargetDate(daily.getTarget_date())
                        .orElse(new PredictionHistory()); // Nếu chưa có thì tạo object mới

                // Đổ dữ liệu vào object
                history.setTargetDate(daily.getTarget_date());
                history.setPredictedPm25(daily.getPredicted_pm25());
                history.setAqiCategory(daily.getAqi_category());

                // Lưu xuống DB (Hibernate sẽ tự động Insert hoặc Update)
                historyRepository.save(history);
            }
            log.info("💾 Đã lưu/cập nhật kết quả vào Database thành công!");

            // 3. Trả kết quả cho Frontend
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Lỗi hệ thống: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}