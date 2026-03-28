FROM node:22 AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci --legacy-peer-deps
COPY . .
RUN npm run build -- --configuration production

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/sepr-group-phase /usr/share/nginx/html
EXPOSE 80
CMD ["nginx","-g","daemon off;"]
