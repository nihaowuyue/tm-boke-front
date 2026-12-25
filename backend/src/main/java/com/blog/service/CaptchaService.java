package com.blog.service;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @file 图形验证码服务
 * @desc 生成带渐变背景、干扰线与扭曲字符的 PNG 验证码，内存缓存并按一次性校验
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
@Service
public class CaptchaService {

    /** 验证码有效期毫秒 */
    private static final long TTL_MS = 5 * 60 * 1000L;
    /** 字符池，去除易混淆的 0/O/1/I */
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    /** 验证码长度 */
    private static final int LENGTH = 4;
    /** 图片尺寸 */
    private static final int WIDTH = 120;
    private static final int HEIGHT = 44;

    /** 验证码缓存：id -> {code, expireAt} */
    private final Map<String, Entry> cache = new ConcurrentHashMap<>();
    private final Random random = new Random();

    /** 缓存项 */
    private static final class Entry {
        final String code;
        final long expireAt;
        Entry(String code, long expireAt) {
            this.code = code;
            this.expireAt = expireAt;
        }
    }

    /**
     * 生成一张验证码图片，返回 id 与 base64 PNG（含 data 前缀）
     * @return 含 captchaId、image 的映射
     */
    public Map<String, Object> generate() {
        cleanup();
        String code = randomCode();
        String image = draw(code);
        String id = UUID.randomUUID().toString().replace("-", "");
        cache.put(id, new Entry(code, System.currentTimeMillis() + TTL_MS));
        Map<String, Object> result = new HashMap<>();
        result.put("captchaId", id);
        result.put("image", image);
        return result;
    }

    /**
     * 一次性校验验证码，无论成功与否都移除，防止重复使用
     * @param id 验证码 ID
     * @param input 用户输入
     * @return true 正确且未过期
     */
    public boolean verify(String id, String input) {
        if (id == null || input == null) {
            return false;
        }
        Entry entry = cache.remove(id);
        return entry != null
                && entry.expireAt > System.currentTimeMillis()
                && entry.code.equalsIgnoreCase(input.trim());
    }

    /** 清理过期项，避免内存增长 */
    private void cleanup() {
        long now = System.currentTimeMillis();
        cache.entrySet().removeIf((e) -> e.getValue().expireAt <= now);
    }

    /** 随机生成 4 位字符 */
    private String randomCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) {
            sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    /** 绘制渐变背景、干扰线、噪点与轻微旋转的字符 */
    private String draw(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 浅色渐变背景
        Color c1 = new Color(238, 242, 255);
        Color c2 = new Color(232, 245, 250);
        for (int y = 0; y < HEIGHT; y++) {
            float ratio = (float) y / HEIGHT;
            g.setColor(new Color(
                    (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * ratio),
                    (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * ratio),
                    (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * ratio)));
            g.drawLine(0, y, WIDTH, y);
        }

        // 干扰线
        g.setStroke(new BasicStroke(1.2f));
        for (int i = 0; i < 6; i++) {
            g.setColor(new Color(120 + random.nextInt(100), 120 + random.nextInt(100), 200 + random.nextInt(55), 140));
            g.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT), random.nextInt(WIDTH), random.nextInt(HEIGHT));
        }

        // 噪点
        for (int i = 0; i < 40; i++) {
            g.setColor(new Color(90, 100, 180, 90));
            g.fillRect(random.nextInt(WIDTH), random.nextInt(HEIGHT), 2, 2);
        }

        // 字符，逐个轻微旋转与错位
        Font[] fonts = {new Font("Arial", Font.BOLD, 26), new Font("SansSerif", Font.BOLD, 25)};
        Color[] palette = {new Color(91, 91, 214), new Color(14, 165, 183), new Color(190, 70, 150), new Color(60, 90, 190)};
        int step = (WIDTH - 24) / LENGTH;
        java.awt.geom.AffineTransform base = g.getTransform();
        for (int i = 0; i < code.length(); i++) {
            g.setTransform(base);
            g.setColor(palette[random.nextInt(palette.length)]);
            g.setFont(fonts[random.nextInt(fonts.length)]);
            g.translate(14 + i * step, 30);
            g.rotate((random.nextDouble() - 0.5) * 0.35);
            g.drawString(String.valueOf(code.charAt(i)), 0, 0);
        }
        g.setTransform(base);

        g.dispose();
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(image, "png", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception e) {
            return "";
        }
    }
}
