# ⚽ FIFA World Cup Football Forum

一个基于 Spring Boot + MyBatis + MySQL 的足球论坛系统，专为世界杯足球爱好者打造！

## 🎯 功能特性

### 用户功能
- ✅ 用户注册、登录、退出
- ✅ 管理员账号管理
- ✅ 用户头像自动替换

### 帖子功能
- ✅ 发帖（标题、内容、分类）
- ✅ 帖子自动置顶
- ✅ 帖子软删除（管理员）
- ✅ 帖子编辑（管理员）

### 互动功能
- ✅ 点赞帖子/评论（真实数据存储）
- ✅ 评论帖子（真实数据存储）
- ✅ 评论回复

### 数据管理
- ✅ 真实足球主题 Mock 数据
- ✅ 点赞/评论数量自动递增
- ✅ 数据库持久化存储

## 🛠️ 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 8 | 后端开发语言 |
| Spring Boot | 2.2.9.RELEASE | 后端框架 |
| MyBatis | 2.1.2 | ORM 框架 |
| MySQL | 5.7+ | 数据库 |
| Thymeleaf | 3.0.11.RELEASE | 模板引擎 |
| Bootstrap | 4.3.1 | 前端框架 |
| JavaScript | ES6+ | 前端交互 |

## 📁 项目结构

```
FIFA-World-Cup/
├── src/main/java/com/javaee/bbs/
│   ├── controller/     # 控制器层
│   ├── service/        # 服务层
│   ├── dao/            # 数据访问层（Mapper）
│   ├── entity/         # 实体类
│   ├── config/         # 配置类
│   ├── util/           # 工具类
│   └── App.java        # 启动类
├── src/main/resources/
│   ├── mapper/         # MyBatis 映射文件
│   ├── templates/      # Thymeleaf 模板
│   ├── static/         # 静态资源（CSS/JS/图片）
│   ├── application.properties  # 应用配置
│   └── data.sql        # 初始化数据
├── Dockerfile          # Docker 构建文件
├── docker-compose.yml  # Docker Compose 配置
└── pom.xml             # Maven 配置
```

## 🚀 快速开始

### 环境要求
- JDK 8+
- Maven 3.6+
- MySQL 5.7+

### 本地运行

1. **创建数据库**
```sql
CREATE DATABASE bbs DEFAULT CHARACTER SET utf8mb4;
```

2. **修改数据库配置**
编辑 `src/main/resources/application.properties`：
```properties
spring.datasource.username=root
spring.datasource.password=your_password
```

3. **初始化数据**
```powershell
Get-Content "src/main/resources/data.sql" | mysql -u root -p your_password bbs
```

4. **运行项目**
```powershell
mvn spring-boot:run
```

5. **访问网站**
打开浏览器访问：http://localhost:8082/bbs

### Docker 运行

```powershell
docker-compose up -d
```

## 🔑 默认账号

### 管理员账号
| 用户名 | 密码 |
|--------|------|
| admin | admin123 |
| 超级管理员 | admin888 |

### 普通用户账号
| 用户名 | 密码 |
|--------|------|
| 足球爱好者 | 123456 |
| 世界杯观察员 | 123456 |
| 阿根廷铁杆 | 123456 |
| 法国球迷 | 123456 |
| 巴西桑巴粉 | 123456 |
| 德国战车迷 | 123456 |
| 西班牙斗牛士 | 123456 |
| 英格兰球迷 | 123456 |
| 葡萄牙支持者 | 123456 |
| 梅西忠实粉 | 123456 |
| C罗迷弟 | 123456 |

## 📊 数据库表结构

| 表名 | 说明 |
|------|------|
| user | 用户表 |
| discuss_post | 帖子表 |
| comment | 评论表 |
| like_record | 点赞记录表 |

## 🎨 页面展示

- **首页**：最新帖子列表、热门帖子、快速发帖、积分榜
- **赛事讨论**：世界杯相关讨论
- **球队专区**：豪门球队展示
- **球星风采**：球星展示
- **战术分析**：阵型分析、战术大师
- **个人主页**：用户个人信息
- **管理后台**：帖子管理

## 📝 开发说明

### 密码加密
密码使用 MD5(password + salt) 方式存储。

### 头像替换
头像图片自动通过 API 替换为足球主题图片。

### 数据初始化
项目启动时会自动执行 `data.sql` 初始化数据。

## 📄 许可证

MIT License

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

---

⚽ **Enjoy the Beautiful Game!**
