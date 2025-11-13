# GitHub部署脚本
# 此脚本帮助您将项目推送到GitHub

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   GitHub部署助手" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查Git是否安装
Write-Host "[1/5] 检查Git环境..." -ForegroundColor Yellow
try {
    $gitVersion = git --version 2>&1
    Write-Host "✓ Git已安装: $gitVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ 未找到Git，请先安装Git" -ForegroundColor Red
    Write-Host "下载地址: https://git-scm.com/download/win" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "安装完成后，请重新运行此脚本" -ForegroundColor Yellow
    pause
    exit 1
}

Write-Host ""

# 检查是否已初始化Git仓库
Write-Host "[2/5] 检查Git仓库状态..." -ForegroundColor Yellow
if (Test-Path ".git") {
    Write-Host "✓ Git仓库已初始化" -ForegroundColor Green
} else {
    Write-Host "正在初始化Git仓库..." -ForegroundColor Yellow
    git init
    Write-Host "✓ Git仓库初始化完成" -ForegroundColor Green
}

Write-Host ""

# 添加文件
Write-Host "[3/5] 添加文件到Git..." -ForegroundColor Yellow
git add .
Write-Host "✓ 文件已添加" -ForegroundColor Green

Write-Host ""

# 提交代码
Write-Host "[4/5] 提交代码..." -ForegroundColor Yellow
$commitMessage = Read-Host "请输入提交信息（直接回车使用默认信息）"
if ([string]::IsNullOrWhiteSpace($commitMessage)) {
    $commitMessage = "Initial commit: 学习进度记账管理系统"
}

try {
    git commit -m $commitMessage
    Write-Host "✓ 代码已提交" -ForegroundColor Green
} catch {
    Write-Host "⚠ 提交失败或没有更改需要提交" -ForegroundColor Yellow
}

Write-Host ""

# 配置远程仓库
Write-Host "[5/5] 配置GitHub远程仓库..." -ForegroundColor Yellow
Write-Host ""
Write-Host "请按照以下步骤操作：" -ForegroundColor Cyan
Write-Host "1. 访问 https://github.com 并登录" -ForegroundColor White
Write-Host "2. 点击右上角 '+' → 'New repository'" -ForegroundColor White
Write-Host "3. 填写仓库名称（例如: study-progress-manager）" -ForegroundColor White
Write-Host "4. 选择 Public 或 Private" -ForegroundColor White
Write-Host "5. 不要勾选 'Initialize this repository with a README'" -ForegroundColor White
Write-Host "6. 点击 'Create repository'" -ForegroundColor White
Write-Host ""
Write-Host "创建仓库后，GitHub会显示推送代码的说明" -ForegroundColor Yellow
Write-Host ""

$githubUrl = Read-Host "请输入您的GitHub仓库URL（例如: https://github.com/用户名/仓库名.git）"

if ([string]::IsNullOrWhiteSpace($githubUrl)) {
    Write-Host "⚠ 未输入仓库URL，跳过远程仓库配置" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "您可以稍后手动执行以下命令：" -ForegroundColor Cyan
    Write-Host "  git remote add origin https://github.com/用户名/仓库名.git" -ForegroundColor White
    Write-Host "  git branch -M main" -ForegroundColor White
    Write-Host "  git push -u origin main" -ForegroundColor White
} else {
    # 检查是否已存在远程仓库
    $existingRemote = git remote get-url origin 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "检测到已存在的远程仓库: $existingRemote" -ForegroundColor Yellow
        $update = Read-Host "是否更新为新的URL? (y/n)"
        if ($update -eq "y" -or $update -eq "Y") {
            git remote set-url origin $githubUrl
            Write-Host "✓ 远程仓库URL已更新" -ForegroundColor Green
        }
    } else {
        git remote add origin $githubUrl
        Write-Host "✓ 远程仓库已添加" -ForegroundColor Green
    }
    
    # 设置主分支
    git branch -M main
    
    Write-Host ""
    Write-Host "正在推送到GitHub..." -ForegroundColor Yellow
    Write-Host "（首次推送需要登录GitHub，请按照提示操作）" -ForegroundColor Yellow
    Write-Host ""
    
    try {
        git push -u origin main
        Write-Host ""
        Write-Host "========================================" -ForegroundColor Green
        Write-Host "  ✓ 代码已成功推送到GitHub！" -ForegroundColor Green
        Write-Host "========================================" -ForegroundColor Green
        Write-Host ""
        Write-Host "下一步：部署到免费平台让其他人可以访问" -ForegroundColor Cyan
        Write-Host "请查看 'GitHub部署指南.md' 了解详细步骤" -ForegroundColor Cyan
    } catch {
        Write-Host ""
        Write-Host "⚠ 推送失败，可能的原因：" -ForegroundColor Yellow
        Write-Host "  1. 需要登录GitHub（按照提示操作）" -ForegroundColor White
        Write-Host "  2. 仓库URL不正确" -ForegroundColor White
        Write-Host "  3. 网络连接问题" -ForegroundColor White
        Write-Host ""
        Write-Host "您可以稍后手动执行: git push -u origin main" -ForegroundColor Cyan
    }
}

Write-Host ""
Write-Host "脚本执行完成！" -ForegroundColor Green
Write-Host ""
pause

