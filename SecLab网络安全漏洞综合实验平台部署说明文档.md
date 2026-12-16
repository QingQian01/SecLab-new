# SecLab Linux 部署说明

[项目总览](README.md) · [服务清单](seclab-backend/README.md) · [数据库](database/README.md) · [PVE 环境检查](deploy/docs/PVE部署指南.md)

适用范围为当前仓库的 Linux 部署脚本。Windows 本地开发请看[本地启动](STARTUP.md)。

## 决定部署范围

优先评估 [SecLab Lite](seclab-backend/lite/README.md)。本地构建一个 JAR，服务器按需运行核心业务。以下全量脚本保留给独立服务模式。

对于 2 核 2 GiB 实例，先在本地构建前端，只在服务器验证静态资源和 Nginx。需要登录与课程时，再逐项评估数据库和 JVM 的常驻内存。没有独立后端时，静态预览不具备登录、课程查询和实验功能。

完整部署脚本会在同一台机器上构建应用并启动多组容器。小内存主机应避免直接运行整套脚本。Swap 不能保证并发负载下的响应时间。记录空载和每项服务启动后的可用内存、磁盘等待与响应时间，再决定是否继续。

## 当前脚本会改变什么

| 文件 | 行为与检查重点 |
| --- | --- |
| [bootstrap-mysql.sh](deploy/scripts/bootstrap-mysql.sh) | 初始化 MySQL、授权、导入表和部分演示数据。先检查已有卷、备份与目标库。 |
| [deploy-all.sh](deploy/scripts/deploy-all.sh) | 默认项目目录 `/opt/seclab/SecLab`。覆盖后端 `gradle.properties`，构建用户、课程两个 JAR 和前端，安装 Python 依赖，构建操作环境并启动六组实验。 |
| [systemd 单元](deploy/systemd/) | 主脚本启用用户、课程、AI 三个单元。图片服务另有单元文件，需单独构建和配置。 |
| [Nginx 配置](deploy/nginx/seclab.conf) | 监听 8088，静态根目录为 `/opt/seclab/SecLab/SecLab-FrontEnd-2/dist`。图片请求转至 8086，需确认上游已启动。 |
| [verify-local.sh](deploy/scripts/verify-local.sh) | 包含创建操作会话的 POST 请求，会占用资源。只读检查使用下方命令。 |

## 上线前后检查

1. 保存现有数据库、上传文件、运行配置和上一个可用构建。确认还原方式。新环境核对 JDK 17、Node、Python、MySQL、Nginx 及需要的 Docker 组件。
2. 检查各服务的工作目录、数据库账号、前端构建变量和代理路径。只向外提供必要的业务入口，数据库、容器管理和教学实验放在受控网络。
3. 在隔离环境完成构建和数据库验证。按依赖顺序启动数据库、所需业务服务，再接入前端。服务端使用独立配置管理凭证。
4. 在 Linux 主机上按已启用组件执行以下检查。静态站点返回成功后，还要验证登录、课程查询与图片读取。

```bash
free -h
df -h /
cat /proc/pressure/io
systemctl --failed
nginx -t
curl -fsSI http://127.0.0.1:8088/
curl -fsS http://127.0.0.1:8010/health
```

若接入新服务后出现持续 I/O 等待或请求超时，暂停新增负载，保留 `journalctl` 日志。回退时先恢复上个可用构建和代理配置，数据库变更按对应迁移方案单独处理。
