package com.thanhhai.pm25_backend.dto.ai;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyWeatherInput {
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate date;
    private Double temp_mean;
    private Double temp_max;
    private Double temp_min;
    private Double humidity_mean;
    private Double precipitation_sum;
    private Double wind_speed_mean;
    private Double wind_direction_mean;
    private Double pressure_mean;
    private Double pm25; // Có thể null với ngày tương lai
}