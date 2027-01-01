# 用户登录验证（软件过程综合项目实践）

本项目以极简 Java 控制台程序为业务载体，采用标准 Maven 目录、JUnit 5 和 JaCoCo，演示从需求、设计、代码到测试的可追溯开发过程。

## 本地运行

准备 JDK 11 或更高版本与 Maven 3.9，进入项目根目录。

```shell
mvn clean verify
java -cp target/classes com.demo.ConsoleApp
```

预置演示账户 `admin`，课堂测试密码 `password123`。这是仅用于实验的公开测试凭证。V1.1 运行时需要输入控制台中显示的四位图形字符验证码。连续五次密码错误锁定15分钟，同一次运行内可重复尝试，输入 `q` 退出。

测试结果位于 `target/surefire-reports/`，覆盖率报告位于 `target/site/jacoco/index.html`。

## 过程资产

- [V1.0 需求规格与验收标准](docs/requirements/v1.0.md)
- [接口契约与时序设计](docs/design/login-v1.0.md)
- [测试设计与追溯矩阵](docs/test/plan-v1.0.md)

V1.0 完成基本登录验证；LOGIN-9 完成独立的认证缺陷隔离、修复与回归。V1.1 依据批准的 LOGIN-6 增加锁定与验证码。

- [V1.1 需求规格](docs/requirements/v1.1.md)
- [V1.1 接口、流程及状态转换](docs/design/login-v1.1.md)
- [V1.1 测试与追溯矩阵](docs/test/plan-v1.1.md)
