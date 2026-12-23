package com.blog.security;

import com.blog.common.BusinessException;
import com.blog.common.ResultCode;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.util.Base64;

/**
 * @file RSA 密码密文加解密器
 * @desc 应用启动时生成 2048 位 RSA 密钥对，导出公钥给前端加密密码，私钥解密并校验时间戳防重放
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
@Component
public class RsaPasswordCipher {

    /** RSA 密钥长度（位） */
    private static final int KEY_SIZE = 2048;
    /** 明文与时间戳的分隔符 */
    private static final String SEPARATOR = "|";
    /** 允许的时间偏差（毫秒），5 分钟，超出视为重放或过期请求 */
    private static final long TIMESTAMP_WINDOW_MILLIS = 5 * 60 * 1000L;
    /** PEM 公钥头 */
    private static final String PEM_HEADER = "-----BEGIN PUBLIC KEY-----";
    /** PEM 公钥尾 */
    private static final String PEM_FOOTER = "-----END PUBLIC KEY-----";

    private final KeyPair keyPair;

    public RsaPasswordCipher() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(KEY_SIZE);
            this.keyPair = generator.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException("生成 RSA 密钥对失败", e);
        }
    }

    /**
     * 导出 PEM 格式的 RSA 公钥，供前端加密密码
     * @return PEM 格式公钥字符串
     * @example rsaPasswordCipher.getPublicKeyPem()
     */
    public String getPublicKeyPem() {
        PublicKey publicKey = keyPair.getPublic();
        String base64 = Base64.getEncoder().encodeToString(publicKey.getEncoded());
        return PEM_HEADER + "\n" + base64 + "\n" + PEM_FOOTER;
    }

    /**
     * 用私钥解密前端传来的 RSA 密文，取出明文密码并校验时间戳
     * @param cipherBase64 前端用公钥加密后的 Base64 密文，明文格式为 密码|毫秒时间戳
     * @return 解密后的明文密码
     * @example rsaPasswordCipher.decrypt("base64...")
     */
    public String decrypt(String cipherBase64) {
        if (cipherBase64 == null || cipherBase64.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "密码密文不能为空");
        }
        String plain;
        try {
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.DECRYPT_MODE, keyPair.getPrivate());
            byte[] bytes = cipher.doFinal(Base64.getDecoder().decode(cipherBase64));
            plain = new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "密码解密失败，请刷新页面后重试");
        }

        int separatorIndex = plain.lastIndexOf(SEPARATOR);
        if (separatorIndex < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "密码密文格式不正确");
        }
        String password = plain.substring(0, separatorIndex);
        long timestamp;
        try {
            timestamp = Long.parseLong(plain.substring(separatorIndex + 1));
        } catch (NumberFormatException e) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "密码密文时间戳不正确");
        }
        if (Math.abs(System.currentTimeMillis() - timestamp) > TIMESTAMP_WINDOW_MILLIS) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请求已过期，请重新提交");
        }
        return password;
    }
}
