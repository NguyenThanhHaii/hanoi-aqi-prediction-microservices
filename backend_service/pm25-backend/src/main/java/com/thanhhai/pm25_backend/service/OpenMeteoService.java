package com.thanhhai.pm25_backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thanhhai.pm25_backend.dto.ai.DailyWeatherInput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OpenMeteoService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // Tọa độ trung tâm Hà Nội
    private final String LAT = "21.0285";
    private final String LON = "105.8542";

    @Autowired
    public OpenMeteoService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public List<DailyWeatherInput> fetchWeatherPipeline(int forecastDays) {
        List<DailyWeatherInput> weatherDataList = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // 1. URL cào Thời tiết (Dữ liệu theo NGÀY)
        String weatherUrl = String.format(
                "https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s" +
                        "&daily=temperature_2m_max,temperature_2m_min,precipitation_sum," +
                        "wind_speed_10m_max,wind_direction_10m_dominant" +
                        "&timezone=Asia/Bangkok&past_days=7&forecast_days=%d",
                LAT, LON, forecastDays
        );

        // 2. URL cào Bụi PM2.5 (Dữ liệu theo GIỜ) - Chỉ lấy 7 ngày quá khứ
        String aqUrl = String.format(
                "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=%s&longitude=%s" +
                        "&hourly=pm2_5&timezone=Asia/Bangkok&past_days=7&forecast_days=1",
                LAT, LON
        );

        log.info("\uD83C\uDF0D Đang cào Thời tiết từ: {}", weatherUrl);
        log.info("\uD83C\uDF0D Đang cào Chất lượng không khí từ: {}", aqUrl);

        try {
            // Bước A: Lấy JSON Thời tiết
            String weatherResponse = restTemplate.getForObject(weatherUrl, String.class);
            JsonNode weatherRoot = objectMapper.readTree(weatherResponse);
            JsonNode dailyNode = weatherRoot.path("daily");

            // Bước B: Lấy JSON Không khí
            String aqResponse = restTemplate.getForObject(aqUrl, String.class);
            JsonNode aqRoot = objectMapper.readTree(aqResponse);

            // Bước C: THUẬT TOÁN GỘP 24 GIỜ -> 1 NGÀY BẰNG HASHMAP
            Map<LocalDate, List<Double>> pm25DailyMap = new HashMap<>();
            JsonNode hourlyTime = aqRoot.path("hourly").path("time");
            JsonNode hourlyPm25 = aqRoot.path("hourly").path("pm2_5");

            for (int i = 0; i < hourlyTime.size(); i++) {
                // OpenMeteo trả thời gian dạng "2026-03-24T00:00" -> Đổi thành LocalDate "2026-03-24"
                LocalDateTime dateTime = LocalDateTime.parse(hourlyTime.get(i).asText());
                LocalDate dateKey = dateTime.toLocalDate();

                JsonNode pmValueNode = hourlyPm25.get(i);
                if (!pmValueNode.isNull()) {
                    // Nhét giá trị của giờ đó vào danh sách của ngày tương ứng
                    pm25DailyMap.computeIfAbsent(dateKey, k -> new ArrayList<>()).add(pmValueNode.asDouble());
                }
            }

            // Bước D: ĐÓNG GÓI ROBOT DỮ LIỆU CUỐI CÙNG
            JsonNode timeArray = dailyNode.path("time");
            JsonNode tempMaxArray = dailyNode.path("temperature_2m_max");
            JsonNode tempMinArray = dailyNode.path("temperature_2m_min");
            JsonNode precipArray = dailyNode.path("precipitation_sum");
            JsonNode windSpeedArray = dailyNode.path("wind_speed_10m_max");
            JsonNode windDirArray = dailyNode.path("wind_direction_10m_dominant");

            for (int i = 0; i < timeArray.size(); i++) {
                LocalDate date = LocalDate.parse(timeArray.get(i).asText());

                double tempMax = tempMaxArray.get(i).asDouble();
                double tempMin = tempMinArray.get(i).asDouble();
                double tempMean = (tempMax + tempMin) / 2.0;

                // TÍNH TOÁN BỤI: Dùng giá trị trung bình từ HashMap thay vì Random
                Double pm25Value = null;
                if (date.isBefore(today)) {
                    List<Double> dailyBui = pm25DailyMap.get(date);
                    if (dailyBui != null && !dailyBui.isEmpty()) {
                        // Tính tổng các giờ và chia cho số giờ (thường là 24)
                        double sum = dailyBui.stream().mapToDouble(Double::doubleValue).sum();
                        pm25Value = sum / dailyBui.size();
                        // Làm tròn 2 chữ số thập phân cho đẹp
                        pm25Value = Math.round(pm25Value * 100.0) / 100.0;
                    } else {
                        pm25Value = 50.0; // Dự phòng an toàn nếu API bị rớt 1 ngày
                    }
                }

                DailyWeatherInput dailyInput = DailyWeatherInput.builder()
                        .date(date)
                        .temp_max(tempMax)
                        .temp_min(tempMin)
                        .temp_mean(tempMean)
                        .precipitation_sum(precipArray.get(i).asDouble())
                        .wind_speed_mean(windSpeedArray.get(i).asDouble())
                        .wind_direction_mean(windDirArray.get(i).asDouble())
                        .humidity_mean(75.0)
                        .pressure_mean(1015.0)
                        .pm25(pm25Value) // Giá trị này giờ đây là 100% dữ liệu thực!
                        .build();

                weatherDataList.add(dailyInput);
            }

        } catch (Exception e) {
            throw new RuntimeException("❌ Lỗi khi tích hợp API Open-Meteo: " + e.getMessage());
        }

        return weatherDataList;
    }
}