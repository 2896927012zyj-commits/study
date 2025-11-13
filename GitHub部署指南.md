# GitHub部署指南 - 让其他人可以访问你的应用

本指南将帮助您将学习进度管理系统部署到GitHub，并通过免费平台让其他人可以访问。

## 📋 前置要求

1. **GitHub账号**（如果没有，请先注册：https://github.com）
2. **Git工具**（需要安装）

## 🚀 步骤一：安装Git（如果未安装）

### Windows安装Git：

1. 访问：https://git-scm.com/download/win
2. 下载并安装Git for Windows
3. 安装时选择默认选项即可
4. 安装完成后，重新打开PowerShell或命令提示符

### 验证安装：

```powershell
git --version
```

如果显示版本号，说明安装成功。

---

## 📦 步骤二：将代码推送到GitHub

### 1. 在GitHub上创建新仓库

1. 登录GitHub：https://github.com
2. 点击右上角的 **"+"** → **"New repository"**
3. 填写仓库信息：
   - **Repository name**: `study-progress-manager`（或您喜欢的名称）
   - **Description**: `学习进度记账管理系统`
   - **Visibility**: 选择 **Public**（公开）或 **Private**（私有）
   - **不要勾选** "Initialize this repository with a README"
4. 点击 **"Create repository"**

### 2. 在本地初始化Git并推送代码

在项目目录打开PowerShell，执行以下命令：

```powershell
# 1. 初始化Git仓库
git init

# 2. 添加所有文件
git add .

# 3. 提交代码
git commit -m "Initial commit: 学习进度记账管理系统"

# 4. 添加远程仓库（替换为您的GitHub用户名和仓库名）
git remote add origin https://github.com/您的用户名/study-progress-manager.git

# 5. 设置主分支
git branch -M main

# 6. 推送到GitHub（首次推送需要登录）
git push -u origin main
```

**注意**：首次推送时，GitHub会要求您登录。请按照提示操作。

---

## 🌐 步骤三：部署到免费平台（让其他人可以访问）

由于这是Java Spring Boot应用，需要部署到支持Java的免费平台。推荐以下两个平台：

### 方案A：Railway（推荐，最简单）⭐

**优点**：部署简单，自动配置，免费额度充足

#### 部署步骤：

1. **访问Railway**：https://railway.app
2. **注册账号**：使用GitHub账号登录（推荐）
3. **创建新项目**：
   - 点击 **"New Project"**
   - 选择 **"Deploy from GitHub repo"**
   - 授权Railway访问您的GitHub账号
   - 选择您刚创建的仓库 `study-progress-manager`
4. **自动部署**：
   - Railway会自动检测到这是一个Java项目
   - 自动运行 `mvn clean package`
   - 自动启动应用
5. **获取访问链接**：
   - 部署完成后，Railway会生成一个公共URL
   - 例如：`https://your-app-name.up.railway.app`
   - 点击 **"Settings"** → **"Generate Domain"** 可以生成自定义域名

#### Railway免费额度：
- 每月 $5 免费额度
- 足够运行一个小型应用
- 应用休眠后首次访问会稍慢（约30秒）

---

### 方案B：Render（备选方案）

**优点**：完全免费，但应用休眠后首次访问较慢

#### 部署步骤：

1. **访问Render**：https://render.com
2. **注册账号**：使用GitHub账号登录
3. **创建Web Service**：
   - 点击 **"New +"** → **"Web Service"**
   - 连接您的GitHub仓库
   - 选择仓库 `study-progress-manager`
4. **配置部署**：
   - **Name**: `study-progress-manager`
   - **Environment**: `Java`
   - **Build Command**: `mvn clean package -DskipTests`
   - **Start Command**: `java -jar target/study-progress-manager-1.0.0.jar`
   - **Plan**: 选择 **Free**
5. **部署**：
   - 点击 **"Create Web Service"**
   - 等待部署完成（约5-10分钟）
6. **获取访问链接**：
   - 部署完成后，Render会生成一个URL
   - 例如：`https://study-progress-manager.onrender.com`

#### Render免费计划：
- 完全免费
- 应用15分钟无访问会自动休眠
- 休眠后首次访问需要约30-60秒唤醒

---

## ✅ 部署完成后的操作

### 1. 测试访问

使用部署平台提供的URL访问您的应用，例如：
- Railway: `https://your-app-name.up.railway.app`
- Render: `https://study-progress-manager.onrender.com`

### 2. 默认管理员账户

首次访问时，系统会自动创建管理员账户：
- **用户名**: `root`
- **密码**: `123`

**⚠️ 重要**：部署到公网后，请立即修改管理员密码！

### 3. 分享链接

将部署URL分享给其他人，他们就可以访问您的应用了！

---

## 🔧 常见问题

### Q1: 部署失败怎么办？

**A**: 检查以下几点：
1. 确保 `pom.xml` 文件存在且正确
2. 确保所有代码已推送到GitHub
3. 查看部署平台的日志，查找错误信息
4. 确保Java版本兼容（项目使用Java 8）

### Q2: 数据库数据会丢失吗？

**A**: 
- Railway和Render的免费计划中，数据存储在临时文件系统中
- 应用重启或重新部署时，数据可能会丢失
- 建议定期备份数据库文件（`study_progress.db`）

### Q3: 如何更新应用？

**A**: 
1. 修改代码后，在本地提交：
   ```powershell
   git add .
   git commit -m "更新说明"
   git push
   ```
2. 部署平台会自动检测到更新并重新部署

### Q4: 如何查看应用日志？

**A**: 
- **Railway**: 在项目页面点击 **"View Logs"**
- **Render**: 在服务页面点击 **"Logs"** 标签

---

## 📝 快速命令参考

```powershell
# 初始化Git仓库
git init

# 添加文件
git add .

# 提交
git commit -m "提交说明"

# 添加远程仓库
git remote add origin https://github.com/用户名/仓库名.git

# 推送代码
git push -u origin main

# 更新代码
git add .
git commit -m "更新说明"
git push
```

---

## 🎉 完成！

部署完成后，您就可以：
- ✅ 通过URL访问应用
- ✅ 分享链接给其他人
- ✅ 随时随地管理学习记录

如有问题，请查看部署平台的文档或联系支持。

