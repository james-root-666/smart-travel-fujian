# 后端 Dockerfile (放在 App/ 根目录)
FROM java:21

LABEL authors="james"

# 从 app 文件夹复制 jar
COPY app/App.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]