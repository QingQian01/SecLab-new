# SecLab 网络安全实验平台

学生在浏览器里学习课程、进入实验、提交答案并获取引导。教师通过教学班查看学习记录和画像。开发时可以单独运行前端，按需要启动对应的后端服务。

## 从这里开始

| 你要做的事 | 打开这里 |
| --- | --- |
| 用一个 Java 进程联调用户、课程和图片 | [SecLab Lite](seclab-backend/lite/README.md) |
| 在 Windows 上运行项目、检查端口 | [本地启动](STARTUP.md) |
| 改页面、路由或接口地址 | [前端开发](SecLab-FrontEnd-2/README.md) |
| 查服务职责、学习事件流向、构建单个模块 | [后端架构](seclab-backend/README.md) |
| 找业务库、画像库和初始化顺序 | [数据库指南](database/README.md) |
| 评估 Linux 部署、检查资源和回滚路径 | [部署说明](SecLab网络安全漏洞综合实验平台部署说明文档.md) |
| 确认提交和兼容性要求 | [协作规范](AGENTS.md) |

## 代码放在哪里

- `SecLab-FrontEnd-2/src/` 存放 Vue 页面、组件和客户端接口。静态资源放在 `public/`。
- `seclab-backend/` 存放 Kotlin 服务、Python AI 服务、Node 容器接口和各独立实验目录。每个实验保留自己的构建与初始化文件。
- `database/sql/` 维护主初始化与增量 SQL，`shujuku/` 保留分表脚本和专项数据，`testsql/` 保存旧测试样本。
- `deploy/` 存放 Linux 脚本、Nginx 和 systemd 配置。部署脚本依赖当前目录名。
- [历史资料](docs/archive/README.md) 存放旧开发记录和原型。排查启动问题时优先核对当前服务配置。

新增说明尽量贴近对应模块。跨模块启动流程只维护在本地启动页，部署流程只维护在部署说明中。
