# V1.0 测试设计及追溯

## 1. 策略

在实现前依据 AC 建立用例并关联需求（测试左移）。JUnit 自动验证方法契约，PingCode 系统测试记录人工执行结果。对非空和凭证匹配采用等价类划分，对长度范围采用边界值分析，对账号与密码匹配组合采用判定表。

| 输入项 | 有效等价类 | 无效等价类 |
| --- | --- | --- |
| username | 已知账号，长度 1–32 | 账号不存在、null、空字符串、全空白、超长 |
| password | 与账号匹配，长度 1–64 | 密码错误、null、空字符串、全空白、超长 |

## 2. 可追溯用例

| 编号 | 覆盖需求/AC | 方法 | 前置条件 | 步骤及数据 | 预期 |
| --- | --- | --- | --- | --- | --- |
| TC-001 | FR-01/AC-1 | 有效等价类 | 用户已注册 | `login(admin,password123)` | 返回非空 `TOKEN-` 字符串 |
| TC-002 | FR-01/AC-2 | 无效等价类 | 用户已注册 | `admin/wrongpass`、`admin/pass!123` | 返回 null |
| TC-003 | FR-02/AC-3 | 无效等价类 | 程序已启动 | 分别输入 null、空、全空白的账号或密码 | 返回 null |
| TC-004 | FR-01/AC-4 | 无效等价类 | 未注册账号 | `unknown_user/password123` | 返回 null |
| TC-005 | FR-02/AC-3 | 边界值 | 程序已启动 | 构造 31、32、33 字符用户名，正确密码 | 未知或超长账号均返回 null |
| TC-006 | FR-02/AC-3 | 边界值 | 程序已启动 | 用户 admin，构造 63、64、65 字符密码 | 错误或超长密码均返回 null |
| TC-007 | NFR-01 | 安全性 | 存储哈希已配置 | 查看 `STORED_HASH` 并验证正误密码 | 哈希非明文，正确匹配，错误不匹配 |
| TC-008 | NFR-02 | 性能 | 程序可运行 | 执行一次正确登录并计时 | 2 秒内完成 |
| TC-009 | NFR-03 | 系统验收 | 启动控制台 | 分别输入正确凭证、错误密码、空账号、空密码 | 分别显示成功 Token、统一错误、请输入账号、请输入密码 |

对于 TC-005/006，边界内数据仍不是预置合法凭证，因此方法返回值不区分具体校验失败原因，此处结合源码路径审查识别超长拒绝边界。

## 3. 需求—设计—代码—用例追溯矩阵

| 需求 | 设计位置 | 实现 | 覆盖用例 |
| --- | --- | --- | --- |
| FR-01 | 登录设计 §2、§3 | `LoginService.login`、`PasswordEncoder.matches` | TC-001、TC-002、TC-004 |
| FR-02 | 登录设计 §2 | `LoginService.isInvalid` | TC-003、TC-005、TC-006 |
| NFR-01 | 登录设计 §4 | `PasswordEncoder` | TC-007 |
| NFR-02 | 登录设计 §2 | `LoginService.login` | TC-008 |
| NFR-03 | 登录设计 §3 | `ConsoleApp.main` | TC-009 |

执行结果以 Maven Surefire 报告、JaCoCo 报告及 PingCode 测试计划实际执行记录为准。

## 4. PingCode 真实用例编号

| 实验用例 | PingCode 用例 | 关联工作项 |
| --- | --- | --- |
| TC-001 | LOGINTEST-6 | LOGIN-3 |
| TC-002 | LOGINTEST-4 | LOGIN-3 |
| TC-003 | LOGINTEST-5 | LOGIN-3 |
| TC-004 | LOGINTEST-3 | LOGIN-3 |
| TC-005 | LOGINTEST-8 | LOGIN-3 |
| TC-006 | LOGINTEST-7 | LOGIN-3 |
| TC-007 | LOGINTEST-9 | LOGIN-3 |
| TC-008 | LOGINTEST-1 | LOGIN-3 |
| TC-009 | LOGINTEST-2 | LOGIN-3 |

测试计划：V1.0 登录验证验收计划。测试用例维护人及执行人均为本次个人实验账号。
