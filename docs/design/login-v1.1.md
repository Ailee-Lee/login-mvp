# V1.1 防暴力破解设计

## 1. 接口契约

| 方法 | 参数与返回 |
| --- | --- |
| `LoginService.newCaptcha()` | 返回独立挑战编号和五行四位数字图形。 |
| `LoginService.login(String username, String password, String challengeId, String answer)` | 有效凭证和有效验证码同时满足且未锁定时返回非空 Token，否则 null。 |
| `LoginService.authenticate(...)` | 返回 LoginResult，包含状态、Token、剩余尝试次数或剩余锁定秒数。 |

失败状态包含 INVALID_INPUT、CAPTCHA_INVALID、INVALID_CREDENTIALS、LOCKED。成功状态为 SUCCESS。输入限制保持 V1.0 的账号32、密码64字符。生产时钟使用 UTC，JUnit 使用可控时钟。

## 2. 处理流程与状态转换

```mermaid
flowchart TD
  A[获取挑战并输入凭证] --> B{输入是否合法}
  B -- 否 --> F[拒绝]
  B -- 是 --> C{验证码正确且未过期}
  C -- 否 --> F
  C -- 是 --> D{预置账号匹配}
  D -- 否 --> F
  D -- 是 --> E{账户锁定中}
  E -- 是 --> L[返回剩余锁定时间]
  E -- 否 --> G{密码哈希匹配}
  G -- 是 --> H[清除计数并签发Token]
  G -- 否 --> I[失败计数加1]
  I --> J{达到5次}
  J -- 是 --> K[锁定15分钟]
  J -- 否 --> M[提示剩余次数]
```

```mermaid
stateDiagram-v2
  [*] --> Unlocked
  Unlocked --> Unlocked: 错误1至4次
  Unlocked --> Locked: 第5次错误
  Locked --> Locked: 锁定期内尝试
  Locked --> Unlocked: 15分钟期满
  Unlocked --> Success: 正确凭证+有效验证码 / 清零
  Success --> [*]
```

## 3. 安全属性与测试对应

CaptchaService 使用 SecureRandom 生成验证码，UUID 标识挑战，验证时从 Map 移除挑战，从而保障单次使用，过期记录被清理。LoginService 使用静态 Map 记录已知账户失败数及锁定截止时刻，通过同步块确保失败计数和锁定判断的一致性。密码的带盐哈希机制沿用 V1.0。控制台提供可辨识的状态提示。

FR-03 对应 LoginService.authenticate 的计数、锁定、重置（TC-010～014）；FR-04 对应 CaptchaService.issue/verify 与 ConsoleApp.run（TC-015～019）。
