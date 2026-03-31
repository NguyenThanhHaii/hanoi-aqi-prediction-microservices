package com.thanhhai.pm25_backend.service;

import com.thanhhai.pm25_backend.dto.ai.PredictionRequest;
import com.thanhhai.pm25_backend.dto.ai.PredictionResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class AiPredictionService {

    private final RestTemplate restTemplate;

    // Đường dẫn tới trạm FastAPI của chúng ta (Có thể chuyển vào application.properties sau này)
    private final String AI_SERVER_URL = "http://ai-service:8000/predict";

    @Autowired
    public AiPredictionService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Hàm này nhận dữ liệu thời tiết thô, gửi sang Python và lấy về kết quả PM2.5
     */
    public PredictionResponse fetchPredictionFromAi(PredictionRequest request) {
        try {
            // 1. Thiết lập Header: Báo cho Python biết tôi đang gửi một gói JSON chuẩn
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 2. Đóng gói Request (Gồm Body là dữ liệu và Header) vào một bưu kiện
            HttpEntity<PredictionRequest> entity = new HttpEntity<>(request, headers);

            // 3. Thực hiện cuộc gọi POST xuyên biên giới (Giao tiếp HTTP)
            log.info("🚀 Đang gửi dữ liệu sang trạm AI tại: " + AI_SERVER_URL);
            ResponseEntity<PredictionResponse> response = restTemplate.postForEntity(
                    AI_SERVER_URL,
                    entity,
                    PredictionResponse.class
            );

            // 4. Mở bưu kiện trả về và lấy kết quả
            return response.getBody();

        } catch (Exception e) {
            // Bắt lỗi nếu FastAPI chưa bật, sập mạng, hoặc truyền sai dữ liệu
            throw new RuntimeException("❌ Lỗi giao tiếp với trạm AI (FastAPI): " + e.getMessage());
        }
    }
}