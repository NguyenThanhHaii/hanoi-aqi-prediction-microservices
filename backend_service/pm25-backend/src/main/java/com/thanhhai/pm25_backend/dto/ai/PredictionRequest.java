package com.thanhhai.pm25_backend.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PredictionRequest {
    private List<DailyWeatherInput> historical_data;
}