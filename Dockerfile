# ---------- ビルドステージ ----------
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

# 依存関係だけ先にダウンロードしてキャッシュを効かせる
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

# ソースをコピーしてビルド（テストはスキップ）
COPY src ./src
RUN mvn -q -B clean package -DskipTests

# ---------- 実行ステージ ----------
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
