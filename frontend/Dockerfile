# 直接使用 Nginx 镜像，不需要构建
FROM nginx:alpine

# 复制打包好的 dist 文件
COPY dist/ /usr/share/nginx/html/

# 复制 Nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
