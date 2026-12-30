# 用户登录验证（软件过程综合项目实践）

本项目以极简 Java 控制台程序为业务载体，采用标准 Maven 目录、JUnit 5 和 JaCoCo，演示从需求、设计、代码到测试的可追溯开发过程。

## 本地运行

准备 JDK 11 或更高版本与 Maven 3.9，进入项目根目录。

```shell
mvn clean verify
java -cp target/classes com.demo.ConsoleApp
```

预置演示账户 `admin`，课堂测试密码 `password123`。这是仅用于实验的公开测试凭证。

测试结果位于 `target/surefire-reports/`，覆盖率报告位于 `target/site/jacoco/index.html`。

## 过程资产

- [V1.0 需求规格与验收标准](docs/requirements/v1.0.md)
- [接口契约与时序设计](docs/design/login-v1.0.md)
- [测试设计与追溯矩阵](docs/test/plan-v1.0.md)

V1.0 完成基本登录验证。后续在独立需求变更和缺陷演练分支中扩展测试，所有远程工作项号以 PingCode 实际生成的编号为准。
