# 车站售票系统 - 部署说明

## 环境要求

- **JDK**: 17+
- **Maven**: 3.6+
- **Node.js**: 16+
- **MySQL**: 8.0+

## 一、数据库部署

### 1. 创建数据库

```sql
CREATE DATABASE station_ticket DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 导入数据

使用 MySQL 命令行或 Navicat 等工具执行 `database/deploy.sql`：

```bash
mysql -u root -p station_ticket < database/deploy.sql
```

### 3. 默认账号

| 账号类型 | 用户名 | 密码 |
|---------|-------|------|
| 管理员 | admin | admin123 |
| 测试用户 | user1 | user123 |
| 测试用户 | user2 | user123 |
| 测试用户 | user22 | user123 |

## 二、后端部署

### 1. 配置数据库连接

编辑 `backend/src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/station_ticket?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8mb4
    username: root
    password: 你的数据库密码
```

### 2. 编译打包

```bash
cd backend
mvn clean package -DskipTests
```

### 3. 运行

```bash
# 方式一：使用 Maven 运行
mvn spring-boot:run

# 方式二：使用 jar 包运行
java -jar target/ticket-system-1.0.0.jar
```

后端服务默认运行在 `http://localhost:8080`

## 三、前端部署

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 配置 API 地址

编辑 `frontend/vite.config.js`，修改代理配置：

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',  // 后端服务地址
      changeOrigin: true
    }
  }
}
```

### 3. 开发模式运行

```bash
npm run dev
```

前端服务默认运行在 `http://localhost:5173`

### 4. 生产环境打包

```bash
npm run build
```

打包后的文件在 `frontend/dist` 目录，可部署到 Nginx 等 Web 服务器。

## 四、功能测试

### 1. 管理员登录测试

- 访问 `http://localhost:5173`
- 使用账号 `admin` / `admin123` 登录
- 测试车次管理、公告管理、黑名单管理等功能

### 2. 用户购票测试

- 访问 `http://localhost:5173`
- 使用账号 `user1` / `user123` 登录
- 测试余票查询、购票、乘客管理等功能

### 3. 黑名单功能测试

- 管理员将 user22 加入黑名单
- 尝试使用 user22 登录，应提示"该用户已在黑名单中，无法登录"
- 已登录的黑名单用户访问 API 应返回 403 错误

## 五、常见问题

### 1. 端口被占用

如果 8080 端口被占用，修改 `application.yml` 中的端口号：

```yaml
server:
  port: 8081  # 修改为其他端口
```

### 2. 中文乱码

确保 MySQL 数据库和表的字符集为 `utf8mb4`：

```sql
ALTER DATABASE station_ticket CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 余票查询无数据

确保 `deploy.sql` 中的余票数据已正确导入，或检查查询日期是否在数据范围内（当前数据覆盖 2026-03-14 至 2026-03-28）。

## 六、文件说明

```
车站售票系统/
├── database/
│   └── deploy.sql          # 数据库部署脚本（唯一需要的 SQL 文件）
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/       # Java 源代码
│   │   │   └── resources/  # 配置文件
│   │   └── test/
│   ├── pom.xml
│   └── target/             # 编译输出目录
└── frontend/
    ├── src/
    │   ├── views/          # 页面组件
    │   ├── components/     # 公共组件
    │   └── api/            # API 调用
    ├── public/
    ├── package.json
    └── dist/               # 打包输出目录
```

## 七、部署完成检查清单

- [ ] 数据库创建成功
- [ ] deploy.sql 执行成功
- [ ] 后端服务启动成功（http://localhost:8080）
- [ ] 前端服务启动成功（http://localhost:5173）
- [ ] 管理员可以正常登录
- [ ] 用户可以正常登录
- [ ] 余票查询功能正常
- [ ] 黑名单拦截功能正常

---

**部署时间**: 2026-03-14
**版本**: 1.0.0
