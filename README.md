# 在线教育平台

教师发布课程、管理成绩，学生选课、查看成绩单。项目使用 **Vue 3 + Spring Boot + JDBC**，默认在本机运行，无需预装 MySQL。

[快速启动](#快速启动) · [试用流程](#试用流程) · [接口与架构](docs/api.md) · [数据库与开发指南](docs/development.md) · [自动检查](https://github.com/DustinCN/Online_Edu_Platform/actions/workflows/verify.yml)

![学生课程中心，展示软件工程、数据库原理与 Web 应用开发三门示例课程](docs/images/catalog.png)

## 快速启动

准备 JDK 17、Maven 3.9 和 Node.js 22 或 24（含 npm）。在仓库根目录执行命令。首次构建需要联网下载依赖。

**Windows** 下双击 [start-demo.cmd](start-demo.cmd)。它会安装前端依赖、测试、打包和启动应用。等控制台出现 `Started OnlineEduApplication`，打开 [http://127.0.0.1:8080](http://127.0.0.1:8080)。

首次构建成功后，双击 [demo-offline.cmd](demo-offline.cmd) 可以直接运行本地已有的 JAR，无需联网。修改源码后请重新运行 `start-demo.cmd`。

**macOS / Linux** 可在终端执行同样的步骤。

```sh
npm --prefix frontend ci
npm --prefix frontend test
npm --prefix frontend run build
mvn -B -ntp -f backend/pom.xml -Pweb clean verify
java -jar backend/target/online-edu-platform-1.0.0.jar
```

> 默认使用 H2 内存数据库。首次打开没有账号和课程，请先注册教师。按 Ctrl+C 停止应用后，账号、选课和成绩会清空。如需保留数据，请按[开发指南](docs/development.md)配置 MySQL。

## 试用流程

用普通窗口登录教师，另开一个无痕窗口登录学生。两个普通标签页会共用登录状态。下列示例均使用虚构数据，密码自行设置，手机号和身份证号等选填项可以留空。

| 步骤 | 操作 | 可以看到的结果 |
| --- | --- | --- |
| 1 · 教师开课 | 注册工号 `T100`，登录后点击「新建课程」。填写 `CS101`、软件工程、2 学分、32 学时、必修、2026秋 | 教师的「我的课程」和公开课程中心都能看到这门课 |
| 2 · 学生选课 | 在无痕窗口注册学号 `S100`，登录后选择「软件工程」并确认 | 「我的选课」出现课程，「我的成绩」显示待录入 |
| 3 · 教师录分 | 在「我的课程」点击「成绩」，找到 `S100`，点击「录入」并填写 0 | 学生刷新成绩单，看到 0 分和未通过 |
| 4 · 修改成绩 | 教师把 0 修改为 92，学生刷新页面 | 原记录更新为 92 分。再选一门尚未评分的课程，平均分仍是 92.00 |
| 5 · 验证限制 | 学生再次选同一门课，或教师尝试删除已有选课记录的课程 | 页面给出提示，原有记录保留 |

![示例成绩单，软件工程为 92 分，数据库原理待录入，平均分 92.00](docs/images/transcript.png)

## 从哪里读代码

| 关注点 | 入口 |
| --- | --- |
| 页面、导航与请求 | [Vue 页面](frontend/src/views) · [页面路由](frontend/src/router/index.js) · [Axios 请求与错误提示](frontend/src/api/request.js) |
| 接口与权限 | [Controller](backend/src/main/java/com/onlineedu/controller) · [登录拦截器](backend/src/main/java/com/onlineedu/security/AuthInterceptor.java) |
| 业务规则与数据 | [Service](backend/src/main/java/com/onlineedu/service/impl) · [DAO](backend/src/main/java/com/onlineedu/dao/impl) · [建表脚本](backend/src/main/resources/schema.sql) |
| 异常与日志 | [统一异常处理](backend/src/main/java/com/onlineedu/common/GlobalExceptionHandler.java) · [异常测试](backend/src/test/java/com/onlineedu/ExceptionHandlingTest.java) |
| 回归测试 | [选课与成绩流程](backend/src/test/java/com/onlineedu/PlatformFlowTest.java) · [成绩统计](frontend/tests/grade.test.js) |

## 版本与适用范围

- `main` 存放可运行版本，`dev` 用于集成，按具体任务建立短期功能分支。详见[开发与验证步骤](docs/development.md)。
- 早期仓库存放了解包后的后端编译产物。本版用 CFR 0.152 从项目交付包恢复 Java 代码，整理后重新编译，并依据 DAO 的读写逻辑重建表结构。变量名、注释和数据库约束可能与最初工程有差异。前端来自项目组提供的 Vue 源码包，本次整理补充了测试、构建脚本与文档。
- 本项目用于本地教学演示。教师可自行注册，登录令牌保存在服务进程内。请使用虚构数据，避免直接部署到公网。
