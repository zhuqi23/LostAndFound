#!/bin/bash

# 确保脚本在错误时停止
set -e

echo "========================================================"
echo "      安全上传代码到 GitHub (V3 - 智能配置版)"
echo "========================================================"

# 0. 自动修复 safe.directory
CURRENT_DIR=$(pwd)
FIXED_DIR=${CURRENT_DIR//\\//}
echo "[0/6] 正在配置目录信任权限..."
git config --global --add safe.directory "$FIXED_DIR" || echo "配置跳过"

# 1. 初始化
echo "[1/6] 初始化 Git 仓库..."
if [ ! -d ".git" ]; then
    git init
else
    echo "Git 仓库已存在，继续..."
fi

# 2. 询问分支名称
echo ""
echo "请输入您想要创建的新分支名称"
read -p "分支名 [默认为 my-branch]: " BRANCH_NAME
BRANCH_NAME=${BRANCH_NAME:-my-branch}

echo "[2/6] 创建并切换到新分支: $BRANCH_NAME ..."
git checkout -b "$BRANCH_NAME" 2>/dev/null || git checkout "$BRANCH_NAME"

# 3. 智能远程仓库配置 (这是修复的关键！)
echo "[3/6] 检查远程仓库地址..."
EXISTING_URL=$(git remote get-url origin 2>/dev/null || echo "")

if [ -n "$EXISTING_URL" ]; then
    echo "当前检测到的仓库地址是: $EXISTING_URL"
    echo "将使用此地址进行上传。"
else
    # 只有当没有地址时，才询问或设置默认值
    echo "未检测到远程仓库地址。"
    read -p "请输入您的 GitHub 仓库地址 (例如 https://github.com/Yiq-777/LostAndFound.git): " USER_URL
    if [ -z "$USER_URL" ]; then
        echo "未输入地址，将尝试默认地址 (可能会因为权限失败)..."
        git remote add origin https://github.com/zhuqi23/LostAndFound.git
    else
        git remote add origin "$USER_URL"
    fi
fi

# 4. 提交代码
echo "[4/6] 添加文件并提交..."
git add .
git commit -m "Backup code to new branch $BRANCH_NAME" || echo "没有新的更改需要提交"

# 5. 推送
echo "[5/6] 正在推送到远程分支: $BRANCH_NAME ..."
echo "正在尝试连接 GitHub..."
git push -u origin "$BRANCH_NAME"

echo ""
echo "========================================================"
echo "      操作完成！"
echo "========================================================"
