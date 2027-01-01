# V1.1 测试与追溯矩阵

V1.0 用例 TC-001～009 全部在有效验证码的前提下回归；新增 TC-010～019 验证 LOGIN-6。故障 LOGIN-9 的两个单条件匹配场景继续回归。

| 用例 | 需求/验收标准 | PingCode | 关键步骤和预期 |
| --- | --- | --- | --- |
| TC-010 | FR-03/AC-5 | LOGINTEST-10 | 连错4次未锁，剩1次 |
| TC-011 | FR-03/AC-5 | LOGINTEST-11 | 第5次错误锁定900秒 |
| TC-012 | FR-03/AC-5 | LOGINTEST-12 | 第6次正确凭证仍拒绝 |
| TC-013 | FR-03/AC-5 | LOGINTEST-13 | 899秒锁定，900秒解除 |
| TC-014 | FR-03/AC-6 | LOGINTEST-14 | 成功清零，下次失败剩4次 |
| TC-015 | FR-04/AC-7 | LOGINTEST-15 | 正确验证码和凭证签发Token |
| TC-016 | FR-04/AC-8 | LOGINTEST-16 | 错误、空、缺失挑战均拒绝 |
| TC-017 | FR-04/AC-9 | LOGINTEST-17 | 119秒有效，120秒过期 |
| TC-018 | FR-04/AC-8、9 | LOGINTEST-18 | 重复验证码拒绝，失败不增加密码计数 |
| TC-019 | FR-04/AC-7 | LOGINTEST-19 | 观察4位图形字符及成功提示 |

## 验证结果

`LoginServiceTest` 21项基线及缺陷回归、`LoginServiceV11Test` 10项新增业务断言与 `ConsoleAppTest` 8项控制台断言，共39项实际执行，全部通过；通过率100%。

| 需求 | 设计 | 实现 | 测试 |
| --- | --- | --- | --- |
| FR-01、FR-02 | V1.0、V1.1 接口契约 | LoginService.authenticate、PasswordEncoder | TC-001～006 |
| NFR-01～03 | V1.0、V1.1 设计 | PasswordEncoder、LoginService、ConsoleApp | TC-007～009 |
| FR-03 | V1.1 状态转换 | LoginService.authenticate | TC-010～014 |
| FR-04 | V1.1 验证码及流程 | CaptchaService.issue/verify、ConsoleApp.run | TC-015～019 |
