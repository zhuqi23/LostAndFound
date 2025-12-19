#!/bin/bash

# 遇到错误继续执行(方便处理分支已存在等情况)，但在关键步骤报错
# set -e 

echo "========================================"
echo "      正在上传代码到 dev-yiq 分支"
echo "========================================"

# 0. 配置信任目录 (解决 Windows 下可能的 safe.directory 报错)
git config --global --add safe.directory "*"

# 1. 初始化 Git
if [ ! -d ".git" ]; then
    echo "[1/5] 初始化 Git 仓库..."
    git init
else
    echo "[1/5] Git 仓库已存在"
fi

# 2. 配置远程仓库
REMOTE_URL="https://github.com/zhuqi23/LostAndFound.git"
echo "[2/5] 配置远程仓库地址: $REMOTE_URL"

# 检查是否存在 origin
if git remote | grep -q "^origin$"; then
    git remote set-url origin "$REMOTE_URL"
else
    git remote add origin "$REMOTE_URL"
fi

# 3. 切换分支
BRANCH="dev-yiq"
echo "[3/5] 切换/创建分支: $BRANCH"
git checkout -b "$BRANCH" 2>/dev/null || git checkout "$BRANCH"

# 4. 提交代码
echo "[4/5] 提交代码..."
git add .
git commit -m "完善地点、搜索、我的界面及个人信息优化、美化ui" || echo "没有检测到新的修改，继续推送..."

# 5. 推送
echo "[5/5] 推送到 GitHub..."
echo "注意：如果弹出登录窗口，请完成登录。"
git push -u origin "$BRANCH"

echo ""
echo "========================================"
echo "      上传完成！"
echo "========================================"
