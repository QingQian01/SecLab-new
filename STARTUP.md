# 本地启动 · Windows PowerShell

[返回总览](README.md) · [数据库准备](database/README.md) · [服务与端口](seclab-backend/README.md)

日常联调推荐 [SecLab Lite](seclab-backend/lite/README.md)，使用 JDK 17 和一个 JVM。下文保留原多进程流程。两种方式都会占用 8083，请择一启动。

以下命令从仓库根目录执行。每个常驻进程占用一个终端，按 Ctrl+C 停止该进程。

## 只预览页面

```powershell
Set-Location D:\SecLab\SecLab
node --version
npm.cmd --version
if (!(Test-Path .\SecLab-FrontEnd-2\node_modules\.bin\vite.cmd)) {
    npm.cmd --prefix .\SecLab-FrontEnd-2 install
}
npm.cmd --prefix .\SecLab-FrontEnd-2 run dev
```

打开终端打印的 Local 地址，通常是 http://localhost:5173/ 。登录、课程和图片请求需要对应的服务。端口被占用时以 Vite 输出为准。

## 联调用户和课程

先确认 MySQL 8 的实际服务名、库名及账号权限。已有本地数据时先做只读检查，参见[数据库指南](database/README.md)。用户服务启动时可能更新表结构。

```powershell
Get-Service -Name 'MySQL*'
Test-NetConnection 127.0.0.1 -Port 3306
java -version
```

本机已有数据的实例对应 `MySQL80`。若它已停止且 3306 空闲，可在管理员 PowerShell 执行 `Start-Service MySQL80`。原用户和课程模块的 Gradle 工具链声明为 JDK 21。若 Gradle 报找不到 JDK，检查 `JAVA_HOME` 与用户级 Gradle 配置。

按各服务配置提供数据库凭证，避免把口令写入仓库。打开两个 PowerShell 终端，分别在根目录执行一条命令。

```powershell
.\seclab-backend\gradlew.bat -p .\seclab-backend :user-service:bootRun
```

```powershell
.\seclab-backend\gradlew.bat -p .\seclab-backend :experiment-module-service:bootRun
```

验证 8083 和 8084 是否监听，再在页面测试登录和课程列表。需要头像、学习事件或引导时按[后端说明](seclab-backend/README.md)补齐相应服务。

## 需要完整实验环境时

先确认 Docker Desktop 正在运行，Python 依赖、MySQL 和 Node 依赖已就绪。阅读 [start-all-services.bat](seclab-backend/start-all-services.bat) 后再决定是否运行。脚本会启动多组实验、停止并重建部分同名容器、打开多个服务窗口。请先保存容器中的临时数据，在隔离的本地环境运行，避免与手动启动的服务重复。

```powershell
docker ps
.\seclab-backend\start-all-services.bat
```

前端仍需单独启动。停止时在对应窗口按 Ctrl+C，用 `docker ps` 核对容器名，只停止本次启动的容器。不要批量停止电脑上的全部容器。
前端：
cd SecLab-FrontEnd-2
npm run dev
后端：
cd seLab-Backend
$env:MYSQL_USER = "root"
$env:MYSQL_PASSWORD = "root"
$env:USER_SERVICE_JWT_SECRET = [guid]::NewGuid().ToString("N")

.\start-lite.ps1
AI Agent：
cd D:\SecLab\SecLab\seclab-backend\ai-agent-service
$env:SERVICE_HOST = "127.0.0.1"
py main.py
