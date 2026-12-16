# 图片服务

[返回服务清单](../README.md) · [运行配置](src/main/resources/application.properties) · [控制器](src/main/kotlin/me/myot233/seclab/imageservice/controller/ImageController.kt)

独立服务默认监听 `8086`，[Lite](../lite/README.md) 使用 `8083`。[独立启动类](src/main/kotlin/me/myot233/seclab/imageservice/ImageServiceApplication.kt) 排除了数据源和 Hibernate 自动配置。当前控制器直接读写文件，配置中保留的 `imagedb` 不参与图片存取。

在 `seclab-backend` 目录运行 `.\gradlew.bat :image-service:bootRun`。

| 操作 | 路径 | 参数 |
| --- | --- | --- |
| 上传 | `POST /api/images/upload` | multipart 表单，支持 `file`、`image` 或 `avatar` |
| 读取 | `GET /api/images/files/{filename}` | 使用服务返回的文件名 |

文件默认写到相对工作目录 `uploads/images`。切换启动方式时核对工作目录，迁移时保留文件名和用户记录中的引用。
