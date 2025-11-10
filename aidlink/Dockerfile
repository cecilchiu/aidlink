# 使用一個包含 Java 運行環境的基礎映像
FROM openjdk:21-slim

# 將編譯好的 JAR 檔案從 target 目錄複製到容器中
# 注意：請確保 JAR 檔名與您專案編譯後的檔名一致
COPY target/aidlink-0.0.1-SNAPSHOT.jar app.jar

# 暴露應用程式運行的端口 (預設 8080)
EXPOSE 8080

# 容器啟動時執行的指令
ENTRYPOINT ["java","-jar","/app.jar"]
