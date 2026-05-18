# 构建阶段
FROM node:20-alpine AS builder
WORKDIR /app

# 配置npm镜像源
RUN npm config set registry https://registry.npmmirror.com

# 拷贝package文件
COPY package*.json ./

# 安装依赖
RUN npm install

# 拷贝源代码
COPY . .

# 构建
RUN npm run build

# 运行阶段
FROM nginx:alpine
WORKDIR /usr/share/nginx/html

# 删除默认页面
RUN rm -rf ./*

# 从构建阶段复制构建产物
COPY --from=builder /app/dist .

# 复制nginx配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 暴露端口
EXPOSE 3000

# 启动nginx
CMD ["nginx", "-g", "daemon off;"]
