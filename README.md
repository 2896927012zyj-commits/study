# 学习进度记账管理系统 (Java版本)

一个基于 Spring Boot 的 Web 应用程序，用于记录和管理学习进度。

## 功能特性

### 用户功能
- ✅ **用户注册/登录**：安全的用户认证系统
- ✅ **添加学习记录**：记录科目、学习时长、日期和备注
- ✅ **查看记录列表**：浏览所有学习记录
- ✅ **编辑记录**：修改已添加的学习记录
- ✅ **删除记录**：删除不需要的记录
- ✅ **学习统计**：查看总学习时长、记录数和各科目统计
- ✅ **筛选功能**：按科目、日期范围筛选记录

### 管理员功能
- ✅ **后台管理**：管理员专属后台管理界面
- ✅ **用户管理**：创建、编辑、删除用户账户
- ✅ **角色管理**：分配用户角色（管理员/普通用户）
- ✅ **密码重置**：管理员可重置用户密码
- ✅ **系统统计**：查看系统整体数据统计

### 界面特性
- ✅ **美观界面**：现代化的响应式设计
- ✅ **权限控制**：基于角色的访问控制

## 技术栈

- **后端**：Spring Boot 2.7.18
- **前端**：HTML, CSS, JavaScript
- **数据库**：SQLite
- **构建工具**：Maven
- **Java版本**：8

## 环境要求

- JDK 8 或更高版本
- Maven 3.5 或更高版本

## 安装和运行

### 1. 检查Java环境

确保已安装JDK 17或更高版本：

```bash
java -version
```

如果没有安装，请从 [Oracle官网](https://www.oracle.com/java/technologies/downloads/) 或 [OpenJDK](https://adoptium.net/) 下载安装。

### 2. 检查Maven环境

确保已安装Maven：

```bash
mvn -version
```

如果没有安装，请从 [Maven官网](https://maven.apache.org/download.cgi) 下载安装。

### 3. 编译项目

在项目根目录运行：

```bash
mvn clean install
```

### 4. 运行应用

方式1：使用Maven运行

```bash
mvn spring-boot:run
```

方式2：运行JAR文件

```bash
java -jar target/study-progress-manager-1.0.0.jar
```

### 5. 访问应用

在浏览器中打开：**http://localhost:8080**

## 项目结构

```
study-progress-manager/
├── pom.xml                    # Maven配置
├── src/main/
│   ├── java/com/study/       # Java源代码
│   └── resources/            # 资源文件
│       ├── application.properties
│       ├── static/           # CSS/JS
│       └── templates/        # HTML模板
├── start.bat                 # Windows启动脚本
├── DEPLOY.md                 # 部署指南
└── README.md                 # 项目说明
```

## API 接口

- `GET /api/records` - 获取所有记录（支持筛选：subject, start_date, end_date）
- `POST /api/records` - 添加记录
- `PUT /api/records/{id}` - 更新记录
- `DELETE /api/records/{id}` - 删除记录
- `GET /api/statistics` - 获取统计信息
- `GET /api/subjects` - 获取科目列表

## 快速开始

1. 双击 `start.bat` 启动应用（Windows）
2. 或运行 `mvn spring-boot:run`
3. 访问 http://localhost:8080
4. 首次启动会自动创建默认管理员账户：
   - **用户名**: `root`
   - **密码**: `123`

## 默认账户

系统首次启动会自动创建管理员账户：
- **用户名**: `root`
- **密码**: `123`

**重要**：首次登录后请立即修改管理员密码！

## 部署

### 本地部署
详细部署说明请查看 [DEPLOY.md](DEPLOY.md)

### GitHub部署（让其他人可以访问）
**推荐**：查看 [GitHub部署指南.md](GitHub部署指南.md) 了解如何：
- 将代码推送到GitHub
- 部署到免费平台（Railway/Render）
- 生成公共访问链接

**快速开始**：运行 `.\部署到GitHub.ps1` 脚本

## 许可证

本项目仅供学习使用。
