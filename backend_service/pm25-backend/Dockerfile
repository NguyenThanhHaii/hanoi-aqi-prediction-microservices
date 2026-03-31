FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
# Đổi múi giờ chuẩn cho container
ENV TZ=Asia/Bangkok
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
# Copy file đã nén vào Docker
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]