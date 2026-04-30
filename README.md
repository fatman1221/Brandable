# 工大青年街综合服务平台 V1

前后端分离工程：
- `backend`: Spring Boot 3 + Spring Security + JWT + MySQL + MyBatis-Plus
- `frontend`: Vue 3 + Vue Router + Pinia + Element Plus + Vite

## 1. 环境要求

- JDK 17+
- Maven 3.9+
- Node.js 18+（推荐 20+）
- MySQL 8.x

## 2. 数据库配置

默认连接（已写入后端配置）：
- Host: `127.0.0.1`
- Port: `3306`
- DB: `brandable`
- User: `root`
- Password: `12345678`

后端 JDBC 启用了 `createDatabaseIfNotExist=true`，首次启动会自动建库并执行 `schema.sql` + `data.sql`。

## 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认端口：`8080`

初始化测试账号（启动时自动创建，默认密码统一 `123456`）：
- `student01`（学生）
- `teacher01`（教师）
- `merchant01`（商家）
- `admin01`（管理员）

## 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认访问：`http://127.0.0.1:5173/login`

## 5. 最小验收脚本（PowerShell）

```powershell
# 1) 登录
$login = Invoke-RestMethod -Method Post -Uri "http://127.0.0.1:8080/api/auth/login" `
  -ContentType "application/json" `
  -Body '{"username":"admin01","password":"123456"}'

$token = $login.data.token

# 2) 拉取个人信息
Invoke-RestMethod -Method Get -Uri "http://127.0.0.1:8080/api/auth/profile" `
  -Headers @{ Authorization = "Bearer $token" }

# 3) 访问核心列表页（管理员）
Invoke-RestMethod -Method Get -Uri "http://127.0.0.1:8080/api/admin/users" `
  -Headers @{ Authorization = "Bearer $token" }
```

## 6. 常见问题排查

- `401 Unauthorized`: Token 未带上或过期，重新登录。
- `403 Forbidden`: 角色不匹配（例如学生访问 `/api/admin/*`）。
- 前端请求失败：确认后端已在 `8080` 启动，Vite 代理配置为 `/api -> 127.0.0.1:8080`。
- 数据库报错：确认 MySQL 已启动，`root/12345678` 可连接。
- 端口冲突：修改 `backend/src/main/resources/application-dev.yml` 中 `APP_PORT`，或修改 `frontend/vite.config.js` 端口。
