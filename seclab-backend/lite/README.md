# SecLab Lite · 单 JVM 运行

[项目总览](../../README.md) · [原有多进程启动方式](../../STARTUP.md) · [数据库](../../database/README.md)

适合在本地联调账号、教学班、课程、模块、实验包和图片。Lite 复用三个服务的 Kotlin 源码，使用独立的 Gradle 工程、一个 Spring 上下文、一个 JDBC 连接池和一个 HTTP 端口。默认只监听 `127.0.0.1:8083`。原有服务和启动脚本仍可用，切换前先停止占用 8083 的进程。

| 模块 | 接入方式 |
| --- | --- |
| 用户、教学班、Kotlin 画像 | `/stu`、`/admin`、`/api/teacher/teaching-classes`、`/api/profile` |
| 课程、模块、实验包 | `/course`、`/stu/module`、`/lab-package` |
| 图片 | `/api/images`，文件保存在 `IMAGE_UPLOAD_DIR` |
| AI 分析、引导、容器管理 | 独立服务，Lite 不会启动这些进程。相关页面需要另行接入上游。 |

[构建文件](build.gradle.kts) 排除三个独立启动类和重复的课程 CORS 配置，使用用户服务的跨域白名单。错误处理按控制器包区分。所有模块共享同一个 `USER_SERVICE_JWT_SECRET`。开发时修改原模块源码，新增依赖时同步检查 Lite 的依赖清单。

## 1. 准备 MySQL 8

优先使用已有的 `userservice`。先确认连接目标和备份，检查以下表。Lite 默认关闭自动改表。

```sql
SELECT DATABASE(), @@port;
SHOW TABLES FROM userservice;
```

- 业务表包括 `user`、`class`、`course`、`module`、`module_course`、`teaching_class` 及相关关联表。实验包依赖 [lab_package](../../shujuku/lab_package.sql)。
- 旧版 Kotlin 画像读写 `userservice.learning_event` 和 `userservice.student_profile_snapshot`。缺表时可在核对库名后单独使用[兼容脚本](../../shujuku/userservice_profile_compat.sql)。它只补建缺失表，不会修改已有列或合并 Python 的 `seclab_profile` 数据。
- **仅全新隔离开发实例**可在仓库根目录运行以下批处理。该脚本包含本地演示账号和课程，禁止用于公网生产库。必须使用未开启 `--force` 的 MySQL 客户端批处理，遇到同名库应中止。导入结束应显示 `orphan_course_links = 0`。

```powershell
Get-Content -Raw -Encoding utf8 .\database\sql\init_lite.sql | mysql.exe --default-character-set=utf8mb4 -u root -p
```

## 2. 启动后端

使用 JDK 17 和 PowerShell 7。以下命令从仓库根目录执行，凭证只在当前终端传入。JWT 密钥应保持稳定，不同环境独立设置。无需启动 Docker Desktop、Eureka 或网关。

```powershell
$env:MYSQL_USER = Read-Host 'MySQL 用户名'
$env:MYSQL_PASSWORD = Read-Host 'MySQL 密码' -MaskInput
$env:USER_SERVICE_JWT_SECRET = Read-Host 'JWT 密钥' -MaskInput
.\seclab-backend\start-lite.ps1
```

默认连接 `127.0.0.1:3306/userservice`，可通过 `MYSQL_HOST`、`MYSQL_PORT`、`USER_SERVICE_DB_NAME` 覆盖。启动脚本复用原模块本地上传目录，若原来从别的工作目录运行，请显式设置 `IMAGE_UPLOAD_DIR`、`LAB_PACKAGE_STORAGE_DIR`。结束后关闭终端以清除进程环境。

## 3. 启动前端

另开一个终端，从仓库根目录执行。首次安装依赖见[启动说明](../../STARTUP.md)。

```powershell
Invoke-RestMethod http://127.0.0.1:8083/course/overview-list
npm.cmd --prefix .\SecLab-FrontEnd-2 run dev:lite
```

打开 Vite 输出的地址。`dev:lite` 优先使用 `VITE_LITE_BASE_URL`，默认访问 `http://127.0.0.1:8083`。如 Vite 切换到其他端口，核对 `USER_SERVICE_CORS_ALLOWED_ORIGIN_PATTERNS`。回退时停止 Lite 和前端，使用原服务及 `npm.cmd run dev`。

## 4. 构建和交付

```powershell
.\seclab-backend\gradlew.bat -p .\seclab-backend\lite test bootJar
npm.cmd --prefix .\SecLab-FrontEnd-2 run build
```

将 `seclab-backend/lite/build/libs/seclab-lite.jar` 和前端 `dist/` 放在 Linux 的 `/opt/seclab/lite/` 下。使用独立的 [systemd 模板](../../deploy/systemd/seclab-lite.service) 与 [Nginx 模板](../../deploy/nginx/seclab-lite.conf)。不要同时启用原站点或旧启动脚本。

- 预先创建 `seclab` 系统用户。`/etc/seclab/lite.env` 由管理员维护，每行一个 `名称=值`，设置上面的数据库变量与 JWT 密钥，限制文件读取权限。上传目录默认以 `/var/lib/seclab-lite` 为基准。
- 服务使用 320 MiB 堆上限、640 MiB 进程组内存上限和最多 4 个数据库连接。这些是初始预算。部署前要验证上传、批量导入和并发请求下的实际内存占用。
- Nginx 模板仅供本机验收，监听 `127.0.0.1:8088`，Hash 路由使用站点根路径。未接入的 AI 和实验功能不可用。上线前先验证 `nginx -t`、系统服务状态、持久化路径和访问控制。
