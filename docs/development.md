# 本地开发与版本维护

[首页与试用流程](../README.md) · [接口与架构](api.md)

所有终端命令均从仓库根目录开始。建议使用 JDK 17、Maven 3.9 和 Node.js 22 或 24。Windows PowerShell 若限制运行 npm.ps1，可使用 `npm.cmd`。

## 两个终端分别开发

终端一启动后端，默认监听 `127.0.0.1:8080`。

```sh
mvn -f backend/pom.xml clean spring-boot:run
```

终端二启动 Vue 开发服务。

```sh
npm --prefix frontend ci
npm --prefix frontend run dev
```

打开 [http://127.0.0.1:5173](http://127.0.0.1:5173)。[Vite](../frontend/vite.config.js) 把 `/api` 转发到本地后端。若修改后端的 `SERVER_PORT`，请同时在前端终端设置 `VITE_BACKEND_TARGET` 指向相应地址。

## 选择数据库

默认配置使用 H2，启动时按 [schema.sql](../backend/src/main/resources/schema.sql) 新建四张表。自动化接口测试使用 H2，每个测试结束回滚事务。

### 可选的 MySQL 配置

需要持久保存时，准备一个独立的 MySQL 8 空库。先从仓库根目录启动 MySQL 命令行客户端，以有建表权限的账号执行下面的语句。若有同名旧库，请选用其他空库并相应修改 `DB_URL`。请勿向已有业务库重复导入脚本。

```sql
CREATE DATABASE online_edu CHARACTER SET utf8mb4;
USE online_edu;
SOURCE backend/src/main/resources/schema.sql
```

应用使用具有该库读写权限的账号。[MySQL 配置](../backend/src/main/resources/application-mysql.yml) 默认连接本机 3306 端口的 `online_edu`，启动时不会自动建表。需要其他地址时，用环境变量 `DB_URL` 指定完整 JDBC URL。

先按[首页](../README.md)构建含前端的 JAR。Windows 也可只构建，执行 `.\start-demo.cmd --build-only`。然后在 PowerShell 中启动 MySQL 版。输入的口令不会出现在命令历史里。

```powershell
$credential = Get-Credential -Message '输入本地 MySQL 应用账号'
$env:DB_USERNAME = $credential.UserName
$env:DB_PASSWORD = $credential.GetNetworkCredential().Password
try {
    & "$env:JAVA_HOME\bin\java.exe" -jar backend/target/online-edu-platform-1.0.0.jar --spring.profiles.active=mysql
} finally {
    Remove-Item Env:DB_PASSWORD, Env:DB_USERNAME -ErrorAction SilentlyContinue
    Remove-Variable credential
}
```

先确认 `JAVA_HOME` 指向 JDK 17。重新启动后登录并检查课程是否仍在。两个演示脚本使用默认内存库，不能代替上面的 MySQL 启动命令。当前自动检查仅覆盖 H2，切换数据库时还需在目标实例验证。

## 测试与构建

| 目的 | 命令 |
| --- | --- |
| 安装锁文件中的前端依赖 | `npm --prefix frontend ci` |
| 验证成绩、空值、日期转换 | `npm --prefix frontend test` |
| 运行后端流程与异常测试 | `mvn -f backend/pom.xml test` |
| 构建前端静态文件 | `npm --prefix frontend run build` |
| 把已构建的前端打进后端 JAR | `mvn -B -ntp -f backend/pom.xml -Pweb clean verify` |

使用 `-Pweb` 前应先构建前端。只运行普通 Maven 打包命令时不会包含 Vue 页面。JAR 位于 `backend/target/online-edu-platform-1.0.0.jar`。执行 Maven 的 `clean` 会清理该目录，需重新打包后才能使用离线启动脚本。

[GitHub Actions](../.github/workflows/verify.yml) 在向 `dev` 和 `main` 推送或提交合并请求时运行上述检查，并启动生成的 JAR，验证课程接口、首页和常用页面路径。

## 分支与提交

1. 从最新的 `dev` 创建短期分支，例如 `fix/course-search`。每次提交只描述实际解决的问题。
2. 用 `git status` 和 `git diff --staged` 检查本次提交。保留源码、锁文件、脚本和说明，排除依赖、编译产物、密码、个人文档与日志。
3. 推送功能分支并向 `dev` 提交合并请求，说明改动和验证方法。集成通过后，再将相应版本合入 `main`。
4. 用 `git log --graph --oneline --decorate --all -20` 查看近期提交和分支关系。

## 运行排查

- **首页没有课程**　新建的内存库为空。先注册教师并创建课程，再用另一个浏览器会话登录学生。
- **提示登录失效**　服务重启后旧令牌会失效。使用内存库时要重新注册，使用持久库时重新登录即可。
- **浏览器提示连接失败**　确认控制台已输出 `Started OnlineEduApplication`，再打开 [课程接口](http://127.0.0.1:8080/api/courses) 检查服务。若端口被占用，先检查是否已经启动了一份应用。
- **测试时出现错误日志**　异常测试会主动触发重复键与兜底处理。请查看 Maven 汇总的失败数、错误数和构建结果。
