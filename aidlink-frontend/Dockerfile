# --- 第一階段: 編譯前端專案 ---
FROM node:18-alpine AS build

# 設定工作目錄
WORKDIR /app

# 複製 package.json 和 lock 檔案
COPY package.json pnpm-lock.yaml ./

# 安裝 pnpm
RUN npm install -g pnpm

# 安裝依賴
RUN pnpm install

# 複製整個專案的程式碼
COPY . .

# 執行編譯
RUN pnpm run build

# --- 第二階段: 運行 Nginx ---
FROM nginx:stable-alpine

# 複製編譯好的靜態檔案到 Nginx 的預設目錄
COPY --from=build /app/dist /usr/share/nginx/html

# 複製自訂的 Nginx 設定檔
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 暴露 Nginx 的 80 端口
EXPOSE 80
