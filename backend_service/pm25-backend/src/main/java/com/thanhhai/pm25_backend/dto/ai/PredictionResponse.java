package com.thanhhai.pm25_backend.dto.ai;

import lombok.Data;
import java.util.List;

@Data
public class PredictionResponse {
    private List<DailyPrediction> predictions;
}
