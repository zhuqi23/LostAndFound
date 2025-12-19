#!/bin/bash

# 确保脚本在错误时停止
set -e

echo "========================================================"
echo "      安全上传代码到 GitHub (新建分支模式)"
echo "========================================================"

# 0. 自动修复 safe.directory 问题 (防止权限报错)
CURRENT_DIR=$(pwd)
# 将路径中的反斜杠替换为正斜杠，以适配 git config
FIXED_DIR=${CURRENT_DIR//\\//}
echo "[0/6] 正在配置目录信任权限..."
git config --global --add safe.directory "$FIXED_DIR" || echo "配置跳过或已存在"

# 1. 初始化
echo "[1/6] 初始化 Git 仓库..."
if [ ! -d ".git" ]; then
    git init
else
    echo "Git 仓库已存在，继续..."
fi

# 2. 询问分支名称
echo ""
echo "请输入您想要创建的新分支名称 (例如: dev-backup, my-code 等)"
read -p "分支名 [默认为 my-branch]: " BRANCH_NAME
BRANCH_NAME=${BRANCH_NAME:-my-branch}

echo "[2/6] 创建并切换到新分支: $BRANCH_NAME ..."
git checkout -b "$BRANCH_NAME" 2>/dev/null || git checkout "$BRANCH_NAME"

# 3. 添加远程仓库
echo "[3/6] 检查远程仓库配置..."
git remote remove origin 2>/dev/null || true
git remote add origin https://github.com/zhuqi23/LostAndFound.git

# 4. 提交代码
echo "[4/6] 添加文件并提交..."
git add .
git commit -m "Backup code to new branch $BRANCH_NAME" || echo "没有新的更改需要提交"

# 5. 推送
echo "[5/6] 正在推送到远程分支: $BRANCH_NAME ..."
echo "注意：如果弹出登录窗口，请配合完成登录。"
git push -u origin "$BRANCH_NAME"

echo ""
echo "========================================================"
echo "      成功！代码已上传到分支: $BRANCH_NAME"
echo "      请在 GitHub 页面上切换到 '$BRANCH_NAME' 查看代码。"
echo "========================================================"
