package com.campus.trade.lab;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * 密码哈希实验类，用于对比 BCrypt 与 SHA-256 + 盐的哈希行为与性能差异。
 *
 * <p>本类通过 {@code main} 方法演示以下内容：</p>
 * <ul>
 *   <li>BCrypt 对同一密码两次编码结果不同（内置随机盐）；</li>
 *   <li>BCrypt 的 {@code matches} 校验正确密码与错误密码；</li>
 *   <li>SHA-256 加盐后同盐结果一致、换盐结果不同；</li>
 *   <li>BCrypt 与 SHA-256 各 1000 次的平均耗时对比。</li>
 * </ul>
 *
 * <p>结论：BCrypt 自带随机盐且计算慢，适合密码存储；SHA-256 即使加盐也过快，
 * 不适合直接用于密码存储。</p>
 *
 * <p>本类仅用于教学演示，不是线程安全的，也不应作为生产代码使用。</p>
 *
 * @author 你的名字
 * @version 1.0
 * @since 2024-01-01
 */

public class PasswordLab {
    public static void main(String[] args) throws Exception {
        String password = "123456";
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();   // cost = 10

        // ===== 1. 同一个密码哈希两次 =====
        String bc1 = encoder.encode(password);
        String bc2 = encoder.encode(password);
        System.out.println("BCrypt#1 = " + bc1);
        System.out.println("BCrypt#2 = " + bc2);
        System.out.println("两次相同? " + bc1.equals(bc2) + "  长度=" + bc1.length());

        // ===== 2. verify =====
        System.out.println("verify 正确密码 : " + encoder.matches(password, bc1));
        System.out.println("verify 错一个字符: " + encoder.matches("123457", bc1));

        // ===== 3. SHA-256 + 盐 =====
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String s1 = sha256Hex(salt, password);
        String s2 = sha256Hex(salt, password);
        System.out.println("SHA-256(同盐) 相同? " + s1.equals(s2) + "  长度=" + s1.length());

        byte[] salt2 = new byte[16];
        new SecureRandom().nextBytes(salt2);
        System.out.println("SHA-256(换盐) 相同? " + s1.equals(sha256Hex(salt2, password)));

        // ===== 4. 耗时对比（各 1000 次）=====
        int n = 1000;
        long t0 = System.nanoTime();
        for (int i = 0; i < n; i++) encoder.encode(password);
        long t1 = System.nanoTime();
        System.out.printf("BCrypt  平均 %.3f ms/次%n", (t1 - t0) / 1e6 / n);

        long t2 = System.nanoTime();
        for (int i = 0; i < n; i++) sha256Hex(salt, password);
        long t3 = System.nanoTime();
        System.out.printf("SHA-256 平均 %.5f ms/次%n", (t3 - t2) / 1e6 / n);
    }

    static String sha256Hex(byte[] salt, String password) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt);                                              // 先混盐
        md.update(password.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(md.digest());                 // 32 字节 → 64 个十六进制字符
    }
}
