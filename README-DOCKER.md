# MySQL API Docker 部署指南

## 📦 项目文件说明

- **Dockerfile**: 基于 JAR 包的应用镜像文件
- **docker-compose.yml**: Docker Compose 编排文件
- **.dockerignore**: Docker 构建时忽略的文件
- **init-sql/init.sql**: MySQL 数据库初始化脚本

## 🚀 快速启动

### 前置条件

在使用 Docker 部署之前，需要先构建 JAR 包并复制到项目根目录：

```bash
# 1. 使用 Maven 构建项目
mvn clean package -DskipTests

# 2. 将 JAR 包复制到项目根目录
cp target/*.jar .
```

或者在 Windows 上：

```cmd
# 1. 使用 Maven 构建项目
mvn clean package -DskipTests

# 2. 将 JAR 包复制到项目根目录
copy target\*.jar .
```

确保项目根目录下有 JAR 文件后，再进行 Docker 构建。

### 1. 构建并启动所有服务

```bash
docker-compose up -d
```

### 2. 查看服务状态

```bash
docker-compose ps
```

### 3. 查看应用日志

```bash
# 查看 API 应用日志
docker-compose logs -f mysql-api

# 查看 MySQL 日志
docker-compose logs -f mysql
```

### 4. 停止服务

```bash
docker-compose down
```

### 5. 停止并删除所有数据（包括数据卷）

```bash
docker-compose down -v
```

## 🔧 服务配置

### MySQL 数据库服务

- **容器名称**: mysql-database
- **端口映射**: 3306:3306
- **Root 密码**: 123456
- **默认数据库**: testdb
- **测试用户**: qht / 123456
- **字符集**: utf8mb4
- **数据持久化**: mysql-data 卷

### MySQL API 应用服务

- **容器名称**: mysql-api-app
- **端口映射**: 8080:8080
- **JVM 参数**: -Xms256m -Xmx512m -XX:+UseG1GC

## 📝 测试接口

### 健康检查

```bash
curl http://localhost:8080/api/database/health
```

### 执行 SQL 查询（连接 Docker 内的 MySQL）

```bash
curl -X POST http://localhost:8080/api/database/execute \
  -H "Content-Type: application/json" \
  -d '{
    "url": "jdbc:mysql://mysql:3306/testdb?useSSL=false&serverTimezone=Asia/Shanghai",
    "username": "qht",
    "password": "123456",
    "sql": "SELECT * FROM users"
  }'
```

### 执行 SQL 查询（连接外部 MySQL）

```bash
curl -X POST http://localhost:8080/api/database/execute \
  -H "Content-Type: application/json" \
  -d '{
    "url": "jdbc:mysql://your-host:3306/your-database?useSSL=false&serverTimezone=Asia/Shanghai",
    "username": "your-username",
    "password": "your-password",
    "sql": "SELECT * FROM your_table"
  }'
```

### 执行插入操作

```bash
curl -X POST http://localhost:8080/api/database/execute \
  -H "Content-Type: application/json" \
  -d '{
    "url": "jdbc:mysql://mysql:3306/testdb?useSSL=false&serverTimezone=Asia/Shanghai",
    "username": "qht",
    "password": "123456",
    "sql": "INSERT INTO users (name, age, email) VALUES (\"赵六\", 26, \"zhaoliu@example.com\")"
  }'
```

## 🔍 常用命令

### 进入容器

```bash
# 进入 API 应用容器
docker exec -it mysql-api-app sh

# 进入 MySQL 容器
docker exec -it mysql-database bash
```

### 连接 MySQL 数据库

```bash
docker exec -it mysql-database mysql -uroot -p123456 testdb
```

### 重启服务

```bash
# 重启 API 应用
docker-compose restart mysql-api

# 重启 MySQL
docker-compose restart mysql

# 重启所有服务
docker-compose restart
```

### 重新构建镜像

```bash
# 重新构建并启动
docker-compose up -d --build

# 只构建不启动
docker-compose build
```

### 查看资源使用情况

```bash
docker stats mysql-api-app mysql-database
```

## 🛠️ 故障排查

### 1. 构建时找不到 JAR 包

确保已将 JAR 包复制到项目根目录：
```bash
# Linux/Mac
ls *.jar

# Windows
dir *.jar
```

如果没有 JAR 包，请执行：
```bash
mvn clean package -DskipTests
cp target/*.jar .  # Linux/Mac
# 或
copy target\*.jar .  # Windows
```

### 2. API 无法连接到 MySQL

检查 MySQL 是否就绪：
```bash
docker-compose logs mysql
```

### 3. 应用启动失败

查看应用日志：
```bash
docker-compose logs mysql-api
```

### 4. 端口冲突

修改 `docker-compose.yml` 中的端口映射：
```yaml
ports:
  - "8081:8080"  # 改为其他端口
```

### 5. 内存不足

调整 Dockerfile 中的 JVM 参数：
```dockerfile
ENV JAVA_OPTS="-Xms128m -Xmx256m -XX:+UseG1GC"
```

## 📊 数据库初始化

容器首次启动时会自动执行 `init-sql/init.sql` 脚本，创建测试表和数据。

如需重新初始化数据库：
```bash
# 停止并删除数据卷
docker-compose down -v

# 重新启动
docker-compose up -d
```

## 🌐 网络架构

- **网络名称**: mysql-api-network
- **驱动类型**: bridge
- 所有服务在同一网络中，可通过服务名相互访问

## 💾 数据持久化

MySQL 数据存储在 Docker 卷 `mysql-data` 中，即使删除容器数据也会保留。

查看数据卷：
```bash
docker volume ls
docker volume inspect mysql-api_mysql-data
```

## 🔐 安全建议

生产环境部署时请注意：
1. 修改默认的 MySQL root 密码
2. 使用环境变量文件（.env）管理敏感信息
3. 启用 SSL 连接
4. 配置防火墙规则
5. 定期备份数据库

## 📈 性能优化

1. 调整 MySQL 配置参数
2. 增加 JVM 堆内存
3. 配置 Druid 连接池参数
4. 使用 Docker 容器资源限制

```yaml
mysql-api:
  deploy:
    resources:
      limits:
        cpus: '1'
        memory: 1G
      reservations:
        memory: 512M
```
