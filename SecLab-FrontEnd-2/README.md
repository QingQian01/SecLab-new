# 前端开发

[本地启动](../STARTUP.md) · [后端服务](../seclab-backend/README.md)

## 从页面找到接口

1. [main.ts](src/main.ts) 创建 Vue 应用，加载 [App.vue](src/App.vue) 和 [router.ts](src/router/router.ts)。当前使用 Hash 路由，按地址中 `#` 后的路径查找页面组件。
2. 页面位于 [pages](src/pages/)，布局位于 [layout](src/layout/)，公共组件放在 [components](src/components/)。跨页面实验状态优先检查 [useLabState.ts](src/composables/useLabState.ts)。
3. [api.ts](src/api.ts) 封装业务请求，[auth.ts](src/auth.ts) 处理本地认证状态。排查登录问题时先看浏览器 Network 中的实际请求地址和状态码。
4. [data/index.js](src/data/index.js) 汇总前端实验内容。课程与模块还依赖数据库关联。新增实验时要一起核对模块 ID、课程映射和页面路由。

## 开发环境的默认地址

使用 `npm.cmd run dev:lite` 时，用户、课程和图片统一走 `VITE_LITE_BASE_URL`（默认 http://127.0.0.1:8083）。[地址解析](src/config/services.ts) 保留 AI 与容器服务的独立配置。以下是原多进程模式。

| Vite 变量 | 默认目标 |
| --- | --- |
| `VITE_API_BASE_URL` | http://localhost:8083 |
| `VITE_EXPERIMENT_MODULE_BASE_URL` | http://localhost:8084 |
| `VITE_IMAGE_SERVICE_BASE_URL` | http://localhost:8086/api/images |
| `VITE_DOCKER_API_URL` | 相对路径，经 Vite 代理。直连 Node 时显式配置 http://localhost:3000 |
| `VITE_AGENT_BASE_URL` | http://localhost:8010 |

可在本目录的 `.env.local` 覆盖，修改后重启 Vite。空字符串会保留，表示走相对地址。浏览器可读取 `VITE_` 变量，禁止放入凭证。

[vite.config.ts](vite.config.ts) 仅对匹配的相对路径代理。`/api/agent` 会去掉前缀转到 8010，`/api/docker` 保留路径转到 8010 并支持 WebSocket。生产构建需要单独检查反向代理。

## 提交前检查

在本目录执行以下命令，分别检查类型、测试和构建。脚本定义见 [package.json](package.json)。

```powershell
npm.cmd run vue-tsc -- --noEmit
npm.cmd test
npm.cmd run build
```
