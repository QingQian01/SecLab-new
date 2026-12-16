# PVE 部署检查

[Linux 部署步骤和脚本范围](../../SecLab网络安全漏洞综合实验平台部署说明文档.md) · [数据库依赖](../../database/README.md)

在 PVE 上先确认来宾机资源与隔离范围。以下检查在 Linux 来宾机内执行。

```bash
systemd-detect-virt
nproc
free -h
df -h / /opt
docker info --format '{{.ServerVersion}}'
docker compose version
```

- 虚拟机部署时，核对实际分配的内存、磁盘空间和网络桥接范围。LXC 部署时先确认管理员允许嵌套运行容器，并验证存储驱动、挂载权限和资源限制。
- 默认部署目录是 `/opt/seclab/SecLab`。检查 [systemd](../systemd/) 和 [Nginx](../nginx/seclab.conf) 中的绝对路径。仅覆盖脚本的 `PROJECT_DIR` 无法同步更新这些文件。
- 数据库卷、图片上传目录和实验包需要单独持久化。确认备份可以在独立环境还原。
- 先验收基础业务，再在隔离网络逐组启用需要的实验。记录每组的内存、磁盘延迟和退出后的资源回收情况。
- 更新已有环境前先审阅 [update-from-old.sh](../scripts/update-from-old.sh) 对本机目录、服务与数据的假设。遇到目录或库名差异时先解决映射问题。
