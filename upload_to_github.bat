@echo off
chcp 65001
echo ========================================================
echo       正在准备上传代码到 GitHub...
echo ========================================================
echo.

REM 检查 git 是否存在
where git >nul 2>nul
if %errorlevel% neq 0 (
    echo [错误] 未检测到 Git！
    echo 请先下载并安装 Git: https://git-scm.com/download/win
    echo 安装后请重启此脚本。
    pause
    exit /b
)

echo [1/6] 初始化 Git 仓库...
git init
if %errorlevel% neq 0 (
    echo 初始化失败，请检查是否已安装 Git。
    pause
    exit /b
)

echo.
echo [2/6] 配置忽略文件 (.gitignore)...
REM .gitignore 已经由 AI 创建，此处跳过

echo.
echo [3/6] 设置主分支名称为 main...
git branch -M main

echo.
echo [4/6] 添加远程仓库地址...
REM 先尝试移除可能存在的 origin，避免报错
git remote remove origin >nul 2>nul
git remote add origin https://github.com/zhuqi23/LostAndFound.git

echo.
echo [5/6] 添加并提交文件...
git add .
git commit -m "Initial commit"

echo.
echo [6/6] 推送到 GitHub...
echo 注意：如果弹出登录窗口，请在浏览器中完成登录授权。
git push -u origin main

if %errorlevel% neq 0 (
    echo.
    echo [警告] 推送失败。可能是因为：
    echo 1. 远程仓库非空（如果是新建仓库，请忽略此条）。
    echo 2. 网络问题。
    echo 3. 权限验证失败。
    echo.
    echo 尝试强制推送（慎用，会覆盖远程仓库内容）？
    set /p choice=输入 Y 确认强制推送，输入 N 退出: 
    if /i "%choice%"=="Y" (
        git push -u origin main --force
    )
)

echo.
echo ========================================================
echo       操作结束
echo ========================================================
pause
