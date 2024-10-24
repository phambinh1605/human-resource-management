# Stage 1: Build the Angular application
FROM node:latest AS builder
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm install
COPY . .
RUN npm run build --prod

# Stage 2: Serve the application with Nginx
FROM nginx:alpine
WORKDIR /usr/share/nginx/html
COPY --from=builder /app/dist/front-end/browser /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY entrypoint.sh .
RUN chmod +x entrypoint.sh
# Expose the port on which Nginx will run
EXPOSE 8080

ENTRYPOINT ["/bin/sh", "./entrypoint.sh"]
# Start Nginx
CMD ["nginx", "-g", "daemon off;"]
