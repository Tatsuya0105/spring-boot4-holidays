# ============================
# Build Stage (Java 25 + Maven)
# ============================
FROM eclipse-temurin:25-jdk AS build

WORKDIR /workspace

# Maven wrapper を使えるようにコピー
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# 依存関係の事前ダウンロード
RUN ./mvnw -q dependency:go-offline

# ソースコードコピー
COPY src src

# Spring Boot アプリをビルド
RUN ./mvnw -q package -DskipTests


# ============================
# Run Stage (Java 25 JRE)
# ============================
FROM eclipse-temurin:25-jre

WORKDIR /app

# Build Stage で生成された jar をコピー
COPY --from=build /workspace/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
