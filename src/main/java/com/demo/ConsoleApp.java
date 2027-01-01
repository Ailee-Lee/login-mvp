package com.demo;

import java.io.PrintStream;
import java.util.Scanner;

/** 控制台交互入口，支持在同一次运行中重复登录以观察锁定流程。 */
public class ConsoleApp {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            run(scanner, System.out, new LoginService());
        }
    }

    static void run(Scanner scanner, PrintStream out, LoginService service) {
        out.println("用户登录验证 V1.1（账号输入 q 退出）");
        while (true) {
            out.print("账号：");
            String username = scanner.hasNextLine() ? scanner.nextLine() : "";
            if (username.equals("q")) {
                return;
            }
            out.print("密码：");
            String password = scanner.hasNextLine() ? scanner.nextLine() : "";
            if (username.isBlank()) {
                out.println("请输入账号");
            } else if (password.isBlank()) {
                out.println("请输入密码");
            } else {
                CaptchaService.Challenge challenge = service.newCaptcha();
                out.println("请输入以下四位图形字符验证码（120秒内有效）：");
                out.print(challenge.getDisplay());
                String answer = scanner.hasNextLine() ? scanner.nextLine() : "";
                try {
                    LoginResult result = service.authenticate(username, password, challenge.getId(), answer);
                    if (result.getStatus() == LoginResult.Status.SUCCESS) {
                        out.println("登录成功，访问凭证：" + result.getToken());
                        return;
                    }
                    displayFailure(out, result);
                } catch (IllegalStateException e) {
                    out.println("登录服务暂不可用，请稍后重试");
                    return;
                }
            }
            if (!scanner.hasNextLine()) {
                return;
            }
        }
    }

    private static void displayFailure(PrintStream out, LoginResult result) {
        switch (result.getStatus()) {
            case CAPTCHA_INVALID:
                out.println("验证码错误、缺失或已过期，请重新验证");
                break;
            case LOCKED:
                out.println("账户已锁定，剩余 " + result.getRemainingLockSeconds() + " 秒");
                break;
            case INVALID_INPUT:
                out.println("请输入合法长度的账号和密码");
                break;
            default:
                out.println("账号或密码错误");
                if (result.getRemainingAttempts() >= 0) {
                    out.println("剩余尝试次数：" + result.getRemainingAttempts());
                }
        }
    }
}
