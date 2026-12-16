# MySQL 数据库指南

[本地启动](../STARTUP.md) · [服务配置](../seclab-backend/README.md) · [Linux 初始化脚本](../deploy/scripts/bootstrap-mysql.sh)

使用单 JVM 模式请先看 [Lite 数据库准备](../seclab-backend/lite/README.md)。[init_lite.sql](sql/init_lite.sql) 仅用于全新隔离开发库。旧版 Kotlin 画像表位于业务库，AI 服务另用画像库。

## 先确认连接目标

| 默认库名 | 用途 | 配置来源 |
| --- | --- | --- |
| `userservice` | 账号、班级、课程、模块 | [用户服务](../seclab-backend/user-service/src/main/resources/application.yml)、[课程服务](../seclab-backend/experiment-module-service/src/main/resources/application.yml) |
| `seclab_profile` | 学习事件、会话、答题与画像 | [AI 服务](../seclab-backend/ai-agent-service/config.py) |

[init_seclab_db.sql](sql/init_seclab_db.sql) 创建独立的 `seclab_db`。课程服务的 JDBC 地址固定使用 `userservice`，只修改用户服务的 `USER_SERVICE_DB_NAME` 会让两个服务读到不同的库。

在 DBeaver 或 MySQL 客户端运行以下只读查询，检查实例和关键表。已有业务数据时先备份，再按缺失项核对迁移脚本。

```sql
SELECT @@hostname AS host, @@port AS port, VERSION() AS mysql_version;
SELECT table_schema, table_name
FROM information_schema.tables
WHERE table_schema IN ('userservice', 'seclab_profile', 'imagedb', 'seclab_db')
  AND table_name IN ('user', 'class', 'course', 'module', 'teaching_class',
                     'module_course', 'learning_event', 'lab_session', 'images')
ORDER BY table_schema, table_name;
```

## 新建隔离开发库

1. 业务表来自 [用户初始化](sql/user-service-local-init.sql) 和 [课程初始化](sql/experiment-module-service-local-init.sql)。两份脚本都含初始数据。教学班关联引用课程，课程又引用用户，单纯调整文件顺序不能消除循环依赖。
2. Linux 初始化脚本的 `import_sql` 在导入会话中临时关闭外键检查，并在两次导入之间补齐字段。手工建库时先审阅这些步骤，在空库中分阶段创建基础表、补充关联并验证外键数据。避免在已有库中直接重放整套脚本。
3. [画像初始化](sql/init_seclab_profile.sql) 建立事件与会话表。按功能核对[教学班](sql/teacher_teaching_class.sql)、[课程分析](sql/teacher_course_analysis.sql)、[教学干预](sql/teacher_intervention.sql)和[知识分析](sql/teacher_knowledge_analysis.sql)的后续结构。
4. [图片服务](../seclab-backend/image-service/README.md) 使用文件系统。核对独立上传目录与写入权限。
5. 重新执行上方只读查询。再用测试账号验证登录、课程列表与实验记录。表存在只能证明结构可见。

## 数据维护边界

表结构变更同步检查 [主 SQL](sql/) 与 [分表脚本](../shujuku/)。[教师演示脚本](../shujuku/seed_teacher_demo.README.md) 会清理指定范围内的数据，只适用于隔离测试库。`reset_and_seed_teacher_demo.sql`、`testsql/` 和其他种子脚本不属于日常启动步骤。
