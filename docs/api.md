# 从选课到查分

[首页](../README.md) · [本地开发](development.md) · [后端接口入口](../backend/src/main/java/com/onlineedu/controller)

以学生选择 `CS101` 为例。浏览器发送课程号，后端从登录令牌获取学生身份。分层的好处是每一处规则都有对应的排查位置。

```mermaid
sequenceDiagram
    participant V as Vue 课程中心
    participant A as AuthInterceptor
    participant C as EnrollmentController
    participant S as EnrollmentService
    participant D as CourseDao 与 ScoreDao
    V->>A: POST /api/enrollments，携带登录令牌
    A->>C: 通过登录与学生角色校验
    C->>S: 传入当前学生和课程号
    S->>D: 查询课程状态和已有记录
    alt 课程开放且尚未选过
        S->>D: 新增期末记录，分数为 NULL
        S-->>C: 选课成功
        C-->>V: HTTP 200，code 为 0
    else 已经选过
        S-->>V: 统一异常处理返回 HTTP 400 和提示
    end
```

| 位置 | 职责 |
| --- | --- |
| [页面](../frontend/src/views/CourseCatalog.vue) 和 [请求封装](../frontend/src/api/request.js) | 确认选课、附加令牌、显示成功或错误消息 |
| [拦截器](../backend/src/main/java/com/onlineedu/security/AuthInterceptor.java) | 识别登录用户，检查接口所需角色 |
| [Controller](../backend/src/main/java/com/onlineedu/controller/EnrollmentController.java) | 定义 HTTP 路径、接收请求、组织响应 |
| [Service](../backend/src/main/java/com/onlineedu/service/impl/EnrollmentServiceImpl.java) | 检查课程是否开放、学生是否已选，在事务内完成选课 |
| [DAO](../backend/src/main/java/com/onlineedu/dao/impl/ScoreDaoImpl.java) | 用 JdbcTemplate 执行带参数的 SQL，读写成绩表 |

## 四张表怎样配合

`Teacher` 和 `Student` 保存两类账号，`Course.teacher_id` 指向任课教师。选课与成绩共用 `Score`，由学号、课程号、考试类型组成唯一约束。[查看建表脚本](../backend/src/main/resources/schema.sql)

- 学生选课时写入一条「期末」记录，分数为 `NULL`。成绩单显示「待录入」，不计入平均分。0 分属于已出分的记录。
- 教师可以更新这一行，也可以为同一门课录入期中等其他考试。平均分按已录入的考试记录计算。教师直接为已有学生新增成绩，也会建立该生与课程的关联。
- 下架阻止新选课，原有选课和成绩保留。教师删除某学生在该课的最后一条成绩记录时，其选课关联也会消失。仍有关联记录的课程不能直接删除。

![教师查看软件工程课程并修改示例学生的成绩](images/teacher.png)

## 接口索引

路径均以 `/api` 开头。JSON 请求使用 `Content-Type: application/json`。登录成功后，受保护的请求需带上 `Authorization: Bearer <token>`。令牌默认有效 120 分钟，重启服务会失效。具体字段及校验规则见 [DTO](../backend/src/main/java/com/onlineedu/dto)。

| 方法与路径 | 谁可以访问 | 用途 |
| --- | --- | --- |
| `POST /auth/student/register` | 访客 | 注册学生 |
| `POST /auth/teacher/register` | 访客 | 注册教师 |
| `POST /auth/login` | 访客 | 提交 `account` 和 `password`，返回令牌和角色 |
| `GET /courses` | 所有人 | 列出开放课程，支持 `keyword` |
| `GET /courses/{courseId}` | 开放课程公开 | 下架后仅任课教师和已选学生可查 |
| `GET /courses/mine/teaching` | 教师 | 查看自己讲授的课程 |
| `POST /courses` | 教师 | 新建课程 |
| `PUT /courses/{courseId}` | 任课教师 | 修改课程 |
| `PATCH /courses/{courseId}/status` | 任课教师 | 提交 `{"status":1}` 开放，改为 0 下架 |
| `DELETE /courses/{courseId}` | 任课教师 | 删除无关联记录的课程 |
| `POST /enrollments` | 学生 | 提交 `{"courseId":"CS101"}` 选课 |
| `GET /enrollments/mine` | 学生 | 查询本人选课 |
| `POST /scores` | 任课教师 | 录入成绩，已有相同考试记录时更新 |
| `PUT /scores/{scoreId}` | 任课教师 | 修改分数、考试时间与评语 |
| `DELETE /scores/{scoreId}` | 任课教师 | 删除成绩记录 |
| `GET /scores/mine` | 学生 | 本人成绩单 |
| `GET /scores/course/{courseId}` | 任课教师 | 课程成绩列表 |
| `GET /scores/student/{studentId}/course/{courseId}` | 学生本人或任课教师 | 查询该学生在该课的成绩 |

## 错误消息与日志

在空库中访问 [课程列表](http://127.0.0.1:8080/api/courses)，正常响应为 HTTP 200，JSON 内的 `code` 为 0。

```json
{"code":0,"message":"success","data":[]}
```

同一名学生再次选同一门课时返回 HTTP 400。

```json
{"code":400,"message":"您已选过该课程，请勿重复选课","data":null}
```

[全局异常处理类](../backend/src/main/java/com/onlineedu/common/GlobalExceptionHandler.java) 将异常转换为前端能读取的提示。日志用于开发人员定位问题。普通校验失败不必都打印堆栈。

| HTTP 状态 | 常见原因 | 处理方式 |
| --- | --- | --- |
| 400 | 重复选课、缺少参数、分数越界 | 根据提示修正输入 |
| 401 | 密码错误或登录失效 | 重新登录 |
| 403 | 学生使用教师接口、教师修改他人课程 | 检查角色和课程归属 |
| 404 | 课程不存在或当前用户不可见 | 检查课程号和开放状态 |
| 405 | 请求方法错误 | 核对请求方法 |
| 500 | 数据库访问异常或未预期的服务端异常 | 页面展示简短信息，开发人员查看服务端错误日志 |

兜底处理记录 HTTP 方法、路由模板和异常堆栈，响应不含原始异常详情。请勿公开日志或登录令牌。[对应测试](../backend/src/test/java/com/onlineedu/ExceptionHandlingTest.java)
