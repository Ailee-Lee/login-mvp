package com.demo;

import java.util.Scanner;

/** 极简控制台入口，供系统验收时执行。 */
public class ConsoleApp {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("用户登录验证 V1.0");
            System.out.print("账号：");
            String username = scanner.hasNextLine() ? scanner.nextLine() : "";
            System.out.print("密码：");
            String password = scanner.hasNextLine() ? scanner.nextLine() : "";
            if (username.isBlank()) {
                System.out.println("请输入账号");
                return;
            }
            if (password.isBlank()) {
                System.out.println("请输入密码");
                return;
            }
            try {
                String token = new LoginService().login(username, password);
                if (token == null) {
                    System.out.println("账号或密码错误");
                } else {
                    System.out.println("登录成功，访问凭证：" + token);
                }
            } catch (IllegalStateException e) {
                System.out.println("登录服务暂不可用，请稍后重试");
            }
        }
    }
}
