#!/usr/bin/env bash
# @file 自动部署脚本
# @desc 选择登录方式与部署方式（源码部署/产物部署）后部署到华为云；用法：bash deploy.sh [all|backend|frontend]
# @author WorkBuddy
# @create 2026-12-23
# @version 3.0.0

set -e

HOST="124.71.200.183"
SERVER="root@$HOST"
SSH_OPTS="-o BatchMode=yes -o StrictHostKeyChecking=no"
JAR_NAME="blog-backend-2.0.0.jar"
cd "$(dirname "$0")"
TARGET="${1:-all}"

# 选择登录方式
echo "请选择登录服务器的方式："
echo "  1) 账号密码登录（密文传输）"
echo "  2) 免密登录"
read -r -p "请输入选项 [1/2，默认 2]：" CHOICE
CHOICE="${CHOICE:-2}"

AUTH_MODE="key"
SSH_USER="root"
if [ "$CHOICE" = "1" ]; then
  AUTH_MODE="password"
  read -r -p "服务器用户名 [默认 root]：" SSH_USER
  SSH_USER="${SSH_USER:-root}"
  read -s -r -p "服务器密码：" SSH_PWD
  echo ""
fi

# 选择部署方式
echo "请选择部署方式："
echo "  1) 源码部署（同步源码，远端打包）"
echo "  2) 产物部署（本地打包，上传产物）"
read -r -p "请输入选项 [1/2，默认 1]：" MODE_CHOICE
MODE_CHOICE="${MODE_CHOICE:-1}"
BUILD_MODE="source"
if [ "$MODE_CHOICE" = "2" ]; then
  BUILD_MODE="artifact"
fi

# 上传文件/目录：$1 本地路径（目录以 /. 结尾表示上传内容），$2 远端路径
do_upload() {
  if [ "$AUTH_MODE" = "password" ]; then
    printf '%s\n' "$SSH_PWD" | python3 deploy_helper.py upload "$SSH_USER" "$HOST" "$1" "$2"
  else
    scp $SSH_OPTS -r "$1" "$SERVER:$2"
  fi
}

# 执行远端命令：$1 命令
do_run() {
  if [ "$AUTH_MODE" = "password" ]; then
    printf '%s\n' "$SSH_PWD" | python3 deploy_helper.py run "$SSH_USER" "$HOST" "$1"
  else
    ssh $SSH_OPTS "$SERVER" "$1"
  fi
}

deploy_backend() {
  if [ "$BUILD_MODE" = "artifact" ]; then
    echo "==> 本地打包后端"
    (cd backend && mvn -q -DskipTests package)
    echo "==> 上传后端 jar 并重启服务"
    do_upload "backend/target/$JAR_NAME" "/opt/blog/backend/target/$JAR_NAME"
    do_run 'systemctl restart blog-backend'
  else
    echo "==> 同步后端源码"
    do_upload "backend/src/." "/opt/blog/backend/src/"
    do_upload "backend/pom.xml" "/opt/blog/backend/pom.xml"
    echo "==> 打包后端并重启服务"
    do_run 'cd /opt/blog/backend && mvn -q -DskipTests package && systemctl restart blog-backend'
  fi
}

deploy_frontend() {
  if [ "$BUILD_MODE" = "artifact" ]; then
    echo "==> 本地打包前端"
    (cd frontend && npm install --no-audit --no-fund && npm run build)
    echo "==> 上传前端产物"
    do_upload "frontend/tm-boke-front/." "/opt/blog/frontend/tm-boke-front/"
  else
    echo "==> 同步前端源码"
    do_upload "frontend/src/." "/opt/blog/frontend/src/"
    do_upload "frontend/package.json" "/opt/blog/frontend/package.json"
    do_upload "frontend/vite.config.js" "/opt/blog/frontend/vite.config.js"
    echo "==> 打包前端"
    do_run 'cd /opt/blog/frontend && npm install --no-audit --no-fund && npm run build'
  fi
}

if [ "$TARGET" = "backend" ]; then
  deploy_backend
elif [ "$TARGET" = "frontend" ]; then
  deploy_frontend
else
  deploy_backend
  deploy_frontend
fi

echo "==> 健康检查"
do_run 'sleep 6 && curl -sf http://127.0.0.1:8080/api/web/auth/public-key > /dev/null && echo "后端正常"'
curl -sf "http://$HOST/" > /dev/null && echo "前端正常"
echo "==> 部署完成：http://$HOST"
