## Để chạy Docker
### 1. Kết nối tới docker context
Kiểm tra context hiện tại:
```bash
docker context ls
```
Tạo context mới (nếu chưa có) bằng lệnh sau:
```bash
docker context create --docker host=tcp://10.10.10.102:2375 server-102
```
Chuyển context hiện tại sang context `server-102` mới tạo:
```bash
docker context use server-102
```
### 2. Build Docker image
Để build một service, dùng lệnh:
```bash
docker compose build <service-name>
```
Ví dụ với service `front-end`:
```bash
docker compose build front-end
```
### 3. Chạy
Để chạy service, dùng lệnh:
```bash
docker compose up -d <service-name>
```
Ví dụ với service `front-end`:
```bash
docker compose up -d front-end
```
Để chạy lại toàn bộ service, dùng lệnh:
```bash
docker compose down
docker compose up -d
```
