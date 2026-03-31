import { useState, useEffect } from "react";
import axios from "axios";
import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
} from "recharts";
import {
  Wind,
  Thermometer,
  CloudRain,
  AlertTriangle,
  Activity,
  Calendar,
} from "lucide-react"; // Thêm icon Calendar

function App() {
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // THÊM: State để lưu số ngày muốn dự báo (Mặc định là 3)
  const [forecastDays, setForecastDays] = useState(3);

  // Gọi API mỗi khi biến forecastDays thay đổi
  useEffect(() => {
    const fetchData = async () => {
      setLoading(true); // Bật hiệu ứng loading khi đổi ngày
      try {
        // THÊM: Truyền biến forecastDays vào URL thay vì fix cứng số 3
        const response = await axios.get(
          `http://localhost:8080/api/v1/predictions/auto?days=${forecastDays}`,
        );
        setData(response.data.predictions);
        setLoading(false);
      } catch (err) {
        console.error("Lỗi lấy dữ liệu:", err);
        setError(
          "Không thể kết nối đến Máy chủ dự báo. Vui lòng kiểm tra lại Backend.",
        );
        setLoading(false);
      }
    };

    fetchData();
  }, [forecastDays]); // Mảng dependency chứa forecastDays: Hễ đổi ngày là chạy lại useEffect

  const getAqiColor = (category) => {
    if (!category) return "bg-gray-100 text-gray-800";
    if (category.toLowerCase().includes("tốt"))
      return "bg-green-100 text-green-800 border-green-200";
    if (category.toLowerCase().includes("kém"))
      return "bg-orange-100 text-orange-800 border-orange-200";
    if (category.toLowerCase().includes("xấu"))
      return "bg-red-100 text-red-800 border-red-200";
    if (category.toLowerCase().includes("nguy hại"))
      return "bg-purple-100 text-purple-800 border-purple-200";
    return "bg-yellow-100 text-yellow-800 border-yellow-200";
  };

  if (error)
    return (
      <div className="flex items-center justify-center min-h-screen bg-slate-50">
        <div className="flex flex-col items-center max-w-lg p-6 text-center text-red-700 bg-red-100 rounded-lg shadow-md">
          <AlertTriangle className="w-12 h-12 mb-4" />
          <p className="font-semibold">{error}</p>
        </div>
      </div>
    );

  return (
    <div className="min-h-screen p-6 font-sans bg-slate-100">
      <div className="max-w-6xl mx-auto space-y-6">
        {/* HEADER & BỘ LỌC NGÀY */}
        <header className="flex flex-col items-start justify-between p-6 bg-white shadow-sm md:flex-row md:items-center rounded-xl">
          <div>
            <h1 className="flex items-center gap-3 text-3xl font-extrabold text-slate-800">
              <Activity className="w-8 h-8 text-blue-600" />
              Hệ thống Dự báo Bụi mịn PM2.5
            </h1>
            <p className="mt-2 text-slate-500">
              Dữ liệu được cập nhật theo thời gian thực tại Thủ đô Hà Nội
            </p>
          </div>

          {/* BỘ LỌC NGÀY CHỌN */}
          <div className="flex items-center gap-3 mt-4 md:mt-0 p-2 bg-slate-50 border border-slate-200 rounded-lg">
            <Calendar className="w-5 h-5 text-slate-500 ml-2" />
            <span className="text-sm font-semibold text-slate-700">
              Dự báo:
            </span>
            <select
              value={forecastDays}
              onChange={(e) => setForecastDays(e.target.value)}
              className="px-3 py-1.5 font-bold text-blue-700 bg-white border border-blue-200 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 cursor-pointer"
            >
              <option value={1}>1 Ngày (Hôm nay)</option>
              <option value={3}>3 Ngày tới</option>
              <option value={7}>7 Ngày tới</option>
            </select>
          </div>
        </header>

        {/* PHẦN 1: BIỂU ĐỒ XU HƯỚNG */}
        {loading ? (
          <div className="flex items-center justify-center h-80 bg-white rounded-xl shadow-sm">
            <div className="text-lg font-semibold text-blue-600 animate-pulse">
              ⏳ Đang phân tích dữ liệu AI...
            </div>
          </div>
        ) : (
          <div className="p-6 bg-white shadow-sm rounded-xl">
            <h2 className="mb-6 text-xl font-bold text-slate-700">
              📈 Xu hướng PM2.5 trong {forecastDays} ngày tới
            </h2>
            <div className="w-full h-80">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart
                  data={data}
                  margin={{ top: 5, right: 20, bottom: 5, left: 0 }}
                >
                  <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                  <XAxis dataKey="target_date" stroke="#64748b" />
                  <YAxis stroke="#64748b" />
                  <Tooltip
                    contentStyle={{
                      borderRadius: "8px",
                      border: "none",
                      boxShadow: "0 4px 6px -1px rgb(0 0 0 / 0.1)",
                    }}
                  />
                  <Legend />
                  <Line
                    type="monotone"
                    name="Mức PM2.5 Dự báo (µg/m³)"
                    dataKey="predicted_pm25"
                    stroke="#3b82f6"
                    strokeWidth={3}
                    activeDot={{ r: 8 }}
                  />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </div>
        )}

        {/* PHẦN 2: THẺ THÔNG TIN CHI TIẾT */}
        {!loading && (
          <div className="grid grid-cols-1 gap-6 md:grid-cols-3">
            {data.map((day, index) => (
              <div
                key={index}
                className="flex flex-col overflow-hidden transition-shadow bg-white border shadow-sm border-slate-200 rounded-xl hover:shadow-md"
              >
                {/* Tiêu đề ngày & Badge Cảnh báo */}
                <div
                  className={`p-4 border-b ${getAqiColor(day.aqi_category)}`}
                >
                  <h3 className="text-lg font-bold">
                    {day.target_date === data[0]?.target_date
                      ? "Hôm nay"
                      : day.target_date}
                  </h3>
                  <div className="mt-1 text-3xl font-black">
                    {day.predicted_pm25}{" "}
                    <span className="text-sm font-medium">µg/m³</span>
                  </div>
                  <div className="inline-block px-3 py-1 mt-3 text-sm font-semibold tracking-wide bg-white/50 rounded-full">
                    {day.aqi_category}
                  </div>
                </div>

                {/* Thông số Thời tiết đi kèm */}
                <div className="flex-1 p-5 space-y-4 bg-slate-50">
                  <div className="flex items-center text-slate-700">
                    <Thermometer className="w-5 h-5 mr-3 text-red-500" />
                    <span className="font-medium">Nhiệt độ:</span>
                    <span className="ml-auto font-bold">
                      {day.temp_min}°C - {day.temp_max}°C
                    </span>
                  </div>
                  <div className="flex items-center text-slate-700">
                    <Wind className="w-5 h-5 mr-3 text-blue-400" />
                    <span className="font-medium">Gió tối đa:</span>
                    <span className="ml-auto font-bold">
                      {day.wind_speed} km/h
                    </span>
                  </div>
                  <div className="flex items-center text-slate-700">
                    <CloudRain className="w-5 h-5 mr-3 text-blue-600" />
                    <span className="font-medium">Lượng mưa:</span>
                    <span className="ml-auto font-bold">
                      {day.precipitation} mm
                    </span>
                  </div>
                </div>

                {/* Lời khuyên */}
                <div className="p-4 bg-white border-t border-slate-100">
                  <p className="flex items-start gap-2 text-sm font-medium text-slate-600">
                    <AlertTriangle className="shrink-0 w-5 h-5 text-amber-500" />
                    {day.warning_message}
                  </p>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

export default App;
