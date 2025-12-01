# 故事平台部署说明文档

## 项目概述

故事平台是一个基于Spring Boot + Vue的前后端分离应用，允许用户注册登录，输入关键词自动生成故事、图片和音频。

## 环境要求

### 后端环境
- JDK 1.8+
- Maven 3.6+
- MySQL 5.7+
- Redis (可选，用于缓存)

### 前端环境
- Node.js 14+
- npm 6+

## 部署步骤

### 1. 数据库部署

1. 创建数据库：
```sql
CREATE DATABASE story_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行SQL脚本：
```bash
mysql -u root -p story_platform < backend/src/main/resources/database.sql
```

### 2. 后端部署

1. 配置环境变量：
   - 修改 `backend/src/main/resources/application.yml` 文件：
     - 数据库连接信息
     - JWT密钥
     - API密钥（DeepSeek、通义千问等）

2. 编译打包：
```bash
cd backend
mvn clean package -DskipTests
```

3. 运行应用：
```bash
java -jar target/story-platform-0.0.1-SNAPSHOT.jar
```

4. 或者使用Docker部署：
```bash
# 构建Docker镜像
docker build -t story-platform-backend .

# 运行Docker容器
docker run -d -p 8080:8080 --name story-platform-backend story-platform-backend
```

### 3. 前端部署

1. 安装依赖：
```bash
cd frontend
npm install
```

2. 配置环境变量：
   - 修改 `.env` 文件，设置API基础URL

3. 构建项目：
```bash
npm run build
```

4. 部署静态资源：
   - 将 `dist` 目录下的文件部署到Nginx、Apache等Web服务器

5. Nginx配置示例：
```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        root /path/to/frontend/dist;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

## 配置说明

### 后端配置

#### 数据库配置
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/story_platform?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your-password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

#### JWT配置
```yaml
jwt:
  secret: your-secret-key-change-this-in-production
  expiration: 86400000  # 过期时间（毫秒）
```

#### CORS配置
```yaml
cors:
  allowed-origins: http://localhost:3000,http://localhost:8081
```

#### API密钥配置
```yaml
ai-api:
  deepseek:
    key: your-deepseek-api-key
  tongyi:
    key: your-tongyi-api-key
```

#### 存储路径配置
```yaml
story:
  image:
    storage-path: ${user.dir}/src/main/resources/static/images
```

### 前端配置

#### 环境变量
```
# .env
VUE_APP_API_BASE_URL=http://localhost:8080/api
```

## 项目结构

### 后端结构
```
backend/
├── src/main/java/com/storyplatform/
│   ├── common/          # 通用工具类
│   ├── config/          # 配置类
│   ├── controller/      # 控制器
│   ├── entity/          # 实体类
│   ├── interceptor/     # 拦截器
│   ├── mapper/          # Mapper接口
│   ├── service/         # 服务层
│   ├── utils/           # 工具类
│   └── vo/              # 视图对象
├── src/main/resources/  # 资源文件
└── pom.xml              # Maven配置文件
```

### 前端结构
```
frontend/
├── public/              # 静态资源
├── src/                 # 源代码
│   ├── assets/          # 资源文件
│   ├── components/      # 组件
│   ├── views/           # 页面
│   ├── router/          # 路由配置
│   ├── store/           # 状态管理
│   └── utils/           # 工具类
└── package.json         # npm配置文件
```

## API接口说明

### 认证接口
- **POST /api/auth/register**：用户注册
- **POST /api/auth/login**：用户登录

### 故事接口
- **POST /api/stories/generate**：生成故事
- **GET /api/stories**：获取所有故事
- **GET /api/stories/user**：获取当前用户的故事
- **GET /api/stories/{storyId}/audio/generate**：重新生成音频

## 常见问题及解决方案

1. **JWT认证失败**
   - 检查token是否过期
   - 检查token格式是否正确
   - 检查JWT密钥是否匹配

2. **故事生成失败**
   - 检查API密钥是否有效
   - 检查网络连接是否正常
   - 查看日志获取详细错误信息

3. **图片或音频生成失败**
   - 检查存储路径是否存在且可写
   - 检查API调用是否成功
   - 查看日志获取详细错误信息

## 日志说明

后端日志默认输出到控制台，可配置输出到文件：

```yaml
logging:
  level:
    com.storyplatform: INFO
  file:
    name: logs/story-platform.log
```

## 监控与维护

1. **健康检查**：访问 `/actuator/health` 进行健康检查
2. **指标监控**：访问 `/actuator/metrics` 查看应用指标
3. **日志查看**：使用 `tail -f logs/story-platform.log` 实时查看日志

## 安全注意事项

1. 生产环境中务必修改JWT密钥
2. 不要将API密钥硬编码在代码中
3. 配置HTTPS确保传输安全
4. 定期更新依赖包以修复安全漏洞
5. 实现限流机制防止API滥用

## 性能优化

1. 使用连接池管理数据库连接
2. 合理设置缓存策略
3. 优化数据库查询，添加适当索引
4. 使用异步处理耗时操作
5. 考虑使用CDN加速静态资源访问

## 版本更新记录

### v1.0.0
- 初始版本发布
- 实现用户注册登录功能
- 实现故事生成功能（文本、图片、音频）
- 实现用户-故事关联功能
- 提供完整的部署文档