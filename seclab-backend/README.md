# 后端服务与调用关系

[本地启动](../STARTUP.md) · [前端连接设置](../SecLab-FrontEnd-2/README.md) · [数据库](../database/README.md)

## 按功能定位

[Lite 入口](lite/README.md) 将前三行服务合并到 8083。下表端口对应独立进程模式。

| 功能 | 入口 | 默认端口 | 主要依赖 |
| --- | --- | --- | --- |
| 登录、用户、教学班 | [user-service](user-service/src/main/resources/application.yml) | 8083 | userservice |
| 课程、模块 | [experiment-module-service](experiment-module-service/src/main/resources/application.yml) | 8084 | userservice |
| 头像与图片 | [image-service](image-service/README.md) | 8086 | 上传目录 |
| 引导、学习事件和画像 | [ai-agent-service](ai-agent-service/main.py) | 8010 | seclab_profile、按功能接入外部服务 |
| 前端容器管理请求 | [Node 服务](docker-api-server.js) | 3000 | Docker |
| Kotlin 容器服务 | [docker-service](docker-service/src/main/resources/application.yml) | 8087 | Docker |

[Gradle 工程清单](settings.gradle.kts) 还包括 [gateway](gateway/) 和 [eureka](eureka/)。本地前端可以直接请求各业务服务。Node 接口和 Kotlin 服务分别运行，不能仅凭名称替换端口。

## 学习事件和引导

以实验开始为例，从 [reportLearningEvent](../SecLab-FrontEnd-2/src/api.ts) 的 `LAB_START` 映射进入 `POST /api/events/lab-start`。排查时依次检查 [FastAPI 路由](ai-agent-service/main.py)、[事件存储](ai-agent-service/event_repository.py) 和画像库 `learning_event` 中对应的会话记录。

外部事件批量入口为 `POST /api/external/events/ingest`。主动引导逻辑在 [guidance_service.py](ai-agent-service/guidance_service.py)，知识库配置见 [Dify 说明](ai-agent-service/DIFY_RAG_SETUP.md)。修改采集逻辑前先核对事件字段、去重与失败处理。

## 单独开发

从本目录执行。独立用户服务要求 JDK 21，可只构建有改动的模块。

```powershell
.\gradlew.bat :user-service:build
```

手动启动业务服务时可通过 `MYSQL_HOST`、`MYSQL_PORT`、`MYSQL_USER` 和 `MYSQL_PASSWORD` 配置连接。模块专用变量优先，完整启动脚本还会单独设置部分变量。排查连接失败时核对实际启动方式。

AI 服务使用独立 Python 环境。先参照 [示例配置](ai-agent-service/.env.example) 准备本地 `.env`。以下示例把新环境放在 D 盘，已有可用环境时直接使用对应解释器。

```powershell
Set-Location .\ai-agent-service
$venv = 'D:\30444\DevData\venvs\seclab-ai'
py -m venv $venv
& "$venv\Scripts\python.exe" -m pip install -r requirements.txt
& "$venv\Scripts\python.exe" main.py
```

另开终端请求 `Invoke-RestMethod http://127.0.0.1:8010/health`。外置环境需要手动启动，使用完整脚本时可在同一个 PowerShell 中先执行 `$env:START_AI_AGENT='false'` 防止重复启动。

## 容器范围

后端根目录没有统一的 Compose 文件。各实验目录独立维护 Dockerfile、Compose 和初始化资源。只检查配置时可在本目录执行 `docker compose -f .\sqli-lab\docker-compose.yml config --quiet`。运行实验前核对隔离网络、端口和资源限制。
