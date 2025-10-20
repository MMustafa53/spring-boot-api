# Build aşaması için Maven imajını kullan
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Run aşaması için daha küçük bir Java imajını kullan
FROM openjdk:17-jdk-slim
WORKDIR /app
# Build aşamasında oluşturulan JAR dosyasını kopyala
COPY --from=build /app/target/*.jar app.jar
# Uygulama 8080 portunu dinleyecek
EXPOSE 8080
# Konteyner başladığında uygulamayı çalıştır
ENTRYPOINT ["java","-jar","app.jar"]