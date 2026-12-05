# 大学选课系统（dxxkxt）后端

基于 Spring Boot 3.5.16 + JDK 21（虚拟线程）+ MyBatis-Plus + Sa-Token + Redisson 的大学选课系统后端工程，支持学生/教师/管理员三种角色，覆盖三阶段选课（预选志愿抽签 → 补选先到先得 → 候补自动递补）、冲突检测、成绩、培养方案、评教等完整业务。

配套前端工程：`../dxxkxtVue`（Vue 3 + Vite + Element Plus + ECharts）。

## 技术栈

| 项 | 说明 |
| --- | --- |
| JDK | 21（开启虚拟线程 `spring.threads.virtual.enabled=true`，未使用自定义线程池） |
| 框架 | Spring Boot 3.5.16 + Undertow |
| ORM | MyBatis-Plus 3.5.18 + dynamic-datasource + p6spy |
| 鉴权 | Sa-Token 1.44.0（JWT 模式，loginId 为用户名字符串） |
| 缓存/并发 | Redisson（候补队列 ZSet、分布式锁 lock4j） |
| 文档 | SpringDoc + Knife4j（`/doc.html`） |
| Excel | EasyExcel 3.3.4 |
| 数据库 | MySQL 8.x（utf8mb4） |

## 快速开始

### 1. 环境准备

- JDK 21、Maven 3.8+
- MySQL 8.x（默认 root/root@localhost:3306，见 `boot/src/main/resources/application-dev.yml`）
- Redis（默认 localhost:6379，db 2）

### 2. 初始化数据库

按顺序执行（含建库、业务表与演示数据）：

```sql
source sql/dxxkxt.sql;     -- 基础框架表 + 种子账号
source sql/business.sql;   -- 21 张业务表 + 演示数据 + user 表扩展字段
```

> 中文路径下 mysql `source` 可能失败，可先复制到临时目录再执行。

### 3. 打包与运行

```bash
mvn package -DskipTests
java -jar boot/target/dxxkxt.jar
```

启动后访问：

- 接口文档：http://localhost:8090/doc.html
- 前端页面：http://localhost:5173（在 `dxxkxtVue` 目录下 `npm install && npx vite`）

### 4. 演示账号

| 账号 | 角色 | 密码 |
| --- | --- | --- |
| admin | 管理员 | 123456 |
| teacher | 教师 | 123456 |
| student | 学生 | 123456 |

## 工程结构

```
dxxkxt/
├── sql/                  # 建库脚本（dxxkxt.sql / business.sql）
├── common/               # 公共模块
│   ├── common-core       # R 统一返回、异常、工具类
│   ├── common-mybatisPlus# BaseMapperPlus、PageParam 分页
│   ├── common-redis      # RedisUtils、缓存配置
│   ├── common-satoken    # LoginHelper、Sa-Token DAO
│   ├── common-security   # 鉴权拦截（SecurityConfig）
│   ├── common-log        # @Log 操作日志、事件日志
│   ├── common-excel      # EasyExcel 封装
│   └── ...               # captcha/idempotent/ratelimiter/web/json 等
├── modules/              # 业务模块
│   ├── user              # 用户/角色/RBAC（StpInterfaceImpl）
│   ├── auth              # 账密登录
│   ├── captcha           # 验证码
│   ├── system-log        # 操作/事件日志查询
│   ├── basic             # 基础数据：院系/专业/班级/教室/学期
│   ├── course            # 课程库/先修课/教学班/排课/开课申请
│   ├── selection         # 选课核心：轮次/志愿抽签/补选/候补递补/退课/名单导出
│   ├── teaching          # 成绩/GPA/课表/培养方案/评教/调停课
│   └── ops               # 公告/消息/统计大屏（/statistics/dashboard）
└── boot                  # 启动器（端口 8090）
```

## 核心业务说明

### 三阶段选课（selection 模块）

1. **预选轮次（round_type=1）**：学生按志愿序号（1~3）提交 `selection_wishlist`；轮次结束后管理员执行 `/selectionRound/lottery` 抽签——按教学班聚合志愿，先按志愿序号、同序号内随机，依次原子扣减容量（`UPDATE course_class SET selected_count=selected_count+1 WHERE selected_count<capacity`），中签写 `selection_record`，并向学生发站内消息。
2. **补选轮次（round_type=2/3）**：先到先得直选；满员自动进入候补队列（DB `waitlist` + Redisson ZSet 双写，排名以 DB `priority` 为准）。
3. **退课递补**：退课后按候补顺序自动递补转正，并发消息通知。

### 冲突检测

选课/填志愿时校验：上课时间重叠（星期 + 节次区间 + 周次）、先修课是否通过（score ≥ 60）、本轮学分/门数上限、重复选课。

### 成绩（teaching 模块）

教师录入草稿 → 提交锁定（自动计算等级与 4.0 制绩点）→ 学生查成绩/加权 GPA；支持 Excel 模板下载与导入。

## 关键约定

- 统一返回 `R<T>`（code/msg/data），业务异常用 `R.serviceException("...")`
- 实体主键统一 `@TableId(type = IdType.ASSIGN_ID)` 雪花 ID，逻辑删除字段 `deleted`
- 角色注解：`@SaCheckRole("admin") / "teacher" / "student"`，角色 id 与用户类型对齐（1 学生 2 教师 3 管理员）
- 分页 BO 继承 `PageParam`，接口风格统一 POST
- 余量增减必须用条件 UPDATE 判影响行数，禁止“先查再插”

## 注意事项

- 编译/打包/运行需要直接访问磁盘（沙箱环境下 mvn 会因 target 目录删除被拦截）
- 重新打包前先停止占用 jar 的 java 进程
- Redis 挂掉会导致启动失败（布隆过滤器初始化依赖 Redisson）
