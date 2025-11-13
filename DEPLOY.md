# 部署指南

## 方式一：Railway CLI 部署（推荐，最简单）

### 步骤：

1. **安装 Railway CLI**
   ```powershell
   iwr https://railway.app/install.ps1 | iex
   ```

2. **登录并部署**
   ```powershell
   railway login
   railway init
   railway up
   ```

3. **获取部署URL**
   ```powershell
   railway domain
   ```

---

## 方式二：通过GitHub部署到Railway

1. **安装Git**（如果未安装）
   - 下载：https://git-scm.com/download/win

2. **初始化Git仓库**
   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   ```

3. **创建GitHub仓库并推送**
   ```bash
   git remote add origin https://github.com/你的用户名/仓库名.git
   git branch -M main
   git push -u origin main
   ```

4. **在Railway部署**
   - 访问 https://railway.app
   - 点击 "New Project" → "Deploy from GitHub repo"
   - 选择您的仓库

---

## 方式三：Render部署

1. 完成方式二的步骤1-3（创建GitHub仓库）

2. **在Render部署**
   - 访问 https://render.com
   - 点击 "New +" → "Web Service"
   - 连接GitHub仓库
   - 配置：
     - **Build Command**: `mvn clean package -DskipTests`
     - **Start Command**: `java -jar target/study-progress-manager-1.0.0.jar`

---

## 注意事项

- 免费平台可能不持久化数据，建议定期备份
- 首次部署需要5-10分钟下载依赖
- 应用会自动支持动态端口（通过环境变量PORT）

