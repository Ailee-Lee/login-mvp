# V1.0 登录验证设计说明

## 1. 实现边界

系统采用 Java 单机控制台与类方法接口，无数据库部署。类内预置一个演示账户，密码以带盐 PBKDF2 哈希模拟数据库存储。`ConsoleApp` 负责交互，`LoginService` 负责业务规则，`PasswordEncoder` 负责校验；业务服务返回无状态模拟 Token，便于单元测试。

## 2. 接口契约

| 项目 | 定义 |
| --- | --- |
| 方法 | `String LoginService.login(String username, String password)` |
| username | 必填，长度 1–32，不得全空白，与预置账号精确匹配。 |
| password | 必填，长度 1–64，不得全空白，与存储哈希校验。 |
| 成功 | `TOKEN-` + UUID，非空字符串。 |
| 输入无效或凭证错误 | `null`。 |
| 校验服务异常 | `IllegalStateException` 由控制台捕获，统一提示重试。 |

## 3. 核心时序图

```mermaid
sequenceDiagram
    actor User as 用户
    participant UI as ConsoleApp
    participant LS as LoginService
    participant PE as PasswordEncoder
    User->>UI: 输入账号、密码
    UI->>LS: login(username, password)
    alt 空白、null 或超长
        LS-->>UI: null
    else 输入有效
        alt 账号存在
            LS->>PE: matches(password)
            PE-->>LS: 匹配结果
            alt 密码正确
                LS-->>UI: TOKEN-UUID
            else 密码错误
                LS-->>UI: null
            end
        else 账号不存在
            LS-->>UI: null
        end
    end
    UI-->>User: 成功提示或统一失败提示
```

## 4. 数据与安全

`PasswordEncoder` 使用 JDK 自带 `PBKDF2WithHmacSHA256`，保存固定实验盐和 256 位 Base64 哈希。通过 `MessageDigest.isEqual` 比较字节数组。公开演示密码仅出现在使用说明与测试数据中。本地调用不涉真实账号、登录会话或 HTTP 传输。

## 5. 配置管理

- `main`：仅合入验证完成且经过 PR 审查的交付版本。
- `feature/login-auth-LOGIN-4`：实现 V1.0 登录及关联测试。
- `fix/simulate-ac2-bug`：隔离缺陷复现实验，缺陷引入提交保留在该分支。
- `fix/auth-实际缺陷ID`：从干净基线集成回归修复。
- `feature/captcha-实际任务ID`：经审批后实现 V1.1 防暴力破解需求。

提交消息遵循 Conventional Commits，关联 PingCode 系统生成的完整 `#工作项编号`。配置保护规则要求 PR 及至少一名独立审查人批准，审查后合并。
