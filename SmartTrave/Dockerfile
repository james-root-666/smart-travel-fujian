FROM java:21

LABEL authors="james"

# Install Node.js and pre-install baidu-map mcp server
RUN apt-get update && \
    apt-get install -y curl && \
    curl -fsSL https://deb.nodesource.com/setup_20.x | bash - && \
    apt-get install -y nodejs && \
    npm install -g @baidumap/mcp-server-baidu-map --registry=https://registry.npmmirror.com && \
    apt-get clean && rm -rf /var/lib/apt/lists/*

COPY app/App.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]