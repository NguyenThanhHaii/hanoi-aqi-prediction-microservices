package com.thanhhai.pm25_backend.dto.ai;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDate;

@Data
public class DailyPrediction {
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate target_date;
    private Double predicted_pm25;
    private String aqi_category;
    private String warning_message;

    private Double temp_max;
    private Double temp_min;
    private Double wind_speed;
    private Double precipitation;
}
