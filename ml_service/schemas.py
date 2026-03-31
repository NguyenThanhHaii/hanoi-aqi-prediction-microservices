from pydantic import BaseModel, Field
from typing import List, Optional
from datetime import date 

# 1. Khuôn mẫu Input
class DailyWeatherInput(BaseModel):
    date: date
    temp_mean: float
    temp_max: float
    temp_min: float
    humidity_mean: float
    precipitation_sum: float
    wind_speed_mean: float
    wind_direction_mean: float
    pressure_mean: float
    pm25: Optional[float] = Field(default=None, description="Để null nếu là ngày cần dự báo")

class PredictionRequest(BaseModel):
    historical_data: List[DailyWeatherInput] = Field(..., min_length=8)

# 2. Khuôn mẫu Output MỚI
class DailyPrediction(BaseModel):
    target_date: date
    predicted_pm25: float
    aqi_category: str
    warning_message: str

class PredictionResponse(BaseModel):
    predictions: List[DailyPrediction] = Field(description="Danh sách kết quả dự báo cuốn chiếu")