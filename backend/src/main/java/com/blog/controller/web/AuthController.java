package com.blog.controller.web;

import com.blog.common.BusinessException;
import com.blog.common.Db;
import com.blog.common.Result;
import com.blog.common.ResultCode;
import com.blog.dto.LoginRequest;
import com.blog.dto.RegisterRequest;
import com.blog.entity.User;
import com.blog.mapper.UserMapper;
import com.blog.security.JwtTokenProvider;
import com.blog.security.RsaPasswordCipher;
import com.blog.security.TokenBlacklist;
import com.blog.service.CaptchaService;
import com.blog.service.EmailService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @file 前台认证接口
 * @desc RSA 公钥下发、密文登录、注册、退出、令牌刷新、当前用户信息
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
@RestController
@RequestMapping("/api/web/auth")
@Validated
public class AuthController {

    /** Bearer 头前缀 */
    private static final String BEARER_PREFIX = "Bearer ";
    /** 退出登录时登记令牌的过期秒数，与 accessToken 有效期一致 */
    private static final long TOKEN_EXPIRE_SECONDS = 7200L;
    /** 密码最小长度 */
    private static final int MIN_PASSWORD_LENGTH = 6;
    /** 密码连续失败达到该次数即锁定账号 */
    private static final int MAX_FAIL_COUNT = 5;
    /** 账号锁定响应码，前端据此弹出联系管理员入口 */
    private static final int CODE_LOCKED = 423;
    /** 接收解锁申请的管理员邮箱 */
    private static final String ADMIN_EMAIL = "1052102393@qq.com";

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklist tokenBlacklist;
    private final RsaPasswordCipher rsaPasswordCipher;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final Db db;
    private final CaptchaService captchaService;
    private final EmailService emailService;

    @Value("${blog.jwt.refresh-expire-seconds:2592000}")
    private long refreshExpireSeconds;

    public AuthController(AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider,
                          TokenBlacklist tokenBlacklist, RsaPasswordCipher rsaPasswordCipher,
                          PasswordEncoder passwordEncoder, UserMapper userMapper, Db db,
                          CaptchaService captchaService, EmailService emailService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.tokenBlacklist = tokenBlacklist;
        this.rsaPasswordCipher = rsaPasswordCipher;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.db = db;
        this.captchaService = captchaService;
        this.emailService = emailService;
    }

    /**
     * 获取图形验证码
     * @return 含 captchaId、image 的响应
     * @example GET /api/web/auth/captcha
     */
    @GetMapping("/captcha")
    public Result<Map<String, Object>> captcha() {
        return Result.success(captchaService.generate());
    }

    /**
     * 提交账号解锁申请，写入申请记录并发送邮件通知管理员
     * @param body 含 username、可选 email
     * @param httpRequest 请求，用于提取 IP 与设备摘要
     * @return 统一响应
     * @example POST /api/web/auth/unlock-request {"username":"wmh"}
     */
    @PostMapping("/unlock-request")
    public Result<Void> unlockRequest(@RequestBody Map<String, Object> body, HttpServletRequest httpRequest) {
        String username = body == null || body.get("username") == null
                ? "" : String.valueOf(body.get("username")).trim();
        String email = body == null || body.get("email") == null
                ? "" : String.valueOf(body.get("email")).trim();
        if (username.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请输入被锁定的用户名");
        }
        Map<String, Object> user = db.one("SELECT id, username, email, locked FROM user WHERE username = ?", username);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "账号不存在");
        }
        if (!Integer.valueOf(1).equals(user.get("locked"))) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "该账号未处于锁定状态");
        }
        String ip = clientIp(httpRequest);
        String ua = uaSummary(httpRequest);
        db.update("INSERT INTO unlock_request(username, email, ip, ua) VALUES (?, ?, ?, ?)",
                username, email, ip, ua);
        emailService.notifyAdminUnlock(username, email, ip, ua, ADMIN_EMAIL);
        return Result.success(null);
    }

    /**
     * 获取 RSA 公钥，供前端加密密码
     * @return 统一响应，data.publicKey 为 PEM 格式公钥
     * @example GET /api/web/auth/public-key
     */
    @GetMapping("/public-key")
    public Result<Map<String, Object>> publicKey() {
        return Result.success(Collections.singletonMap("publicKey", rsaPasswordCipher.getPublicKeyPem()));
    }

    /**
     * 用户登录，密码为 RSA 密文，解密后校验并返回令牌与用户信息，同时记录登录日志
     * @param request 登录参数
     * @param httpRequest HTTP 请求，用于提取客户端 IP 与设备摘要
     * @return 统一响应
     * @example POST /api/web/auth/login {"username":"admin","password":"RSA密文"}
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        String username = request.getUsername().trim();
        String ip = clientIp(httpRequest);
        String ua = uaSummary(httpRequest);
        int status = 0;
        String message = "";
        try {
            // 先校验验证码，失败不计入密码失败次数
            if (!captchaService.verify(request.getCaptchaId(), request.getCaptchaCode())) {
                message = "验证码错误或已过期";
                return Result.fail(ResultCode.PARAM_ERROR.getCode(), message);
            }
            // 已锁定账号直接拒绝登录，返回锁定码供前端弹出联系管理员入口
            User account = findUserByAccount(username);
            if (account != null && Integer.valueOf(1).equals(dbScalarInt("SELECT locked FROM user WHERE id = ?", account.getId()))) {
                message = "账号已锁定，请联系管理员解封";
                return Result.fail(CODE_LOCKED, message);
            }
            String rawPassword = rsaPasswordCipher.decrypt(request.getPassword());
            Authentication authentication;
            try {
                authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(username, rawPassword));
            } catch (org.springframework.security.core.AuthenticationException e) {
                message = recordFailure(username);
                return Result.fail(ResultCode.PARAM_ERROR.getCode(), message);
            }
            List<String> roles = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            User user = findUserByAccount(username);
            if (user == null) {
                message = "用户不存在";
                return Result.fail(ResultCode.PARAM_ERROR.getCode(), message);
            }
            db.update("UPDATE user SET fail_count = 0 WHERE id = ?", user.getId());
            status = 1;
            return Result.success(buildAuthData(user, roles));
        } catch (BusinessException e) {
            if (message.isEmpty()) {
                message = e.getMessage();
            }
            throw e;
        } finally {
            recordLogin(username, ip, ua, status, message);
        }
    }

    /**
     * 记录一次密码失败：累加失败次数，达上限则锁定账号
     * @param username 登录账号
     * @return 提示文案，含剩余次数或锁定通知
     */
    private String recordFailure(String username) {
        if (username == null || username.isEmpty()) {
            return "用户名或密码错误";
        }
        Map<String, Object> row = db.one("SELECT id, fail_count FROM user WHERE username = ?", username);
        if (row == null && username.contains("@")) {
            row = db.one("SELECT id, fail_count FROM user WHERE email = ?", username);
        }
        if (row == null) {
            return "用户名或密码错误";
        }
        long id = ((Number) row.get("id")).longValue();
        int fail = row.get("failCount") == null ? 0 : ((Number) row.get("failCount")).intValue() + 1;
        if (fail >= MAX_FAIL_COUNT) {
            db.update("UPDATE user SET fail_count = ?, locked = 1, lock_time = NOW() WHERE id = ?", fail, id);
            return "密码连续错误 " + fail + " 次，账号已锁定，请联系管理员解封";
        }
        db.update("UPDATE user SET fail_count = ? WHERE id = ?", fail, id);
        return "用户名或密码错误，还可尝试 " + (MAX_FAIL_COUNT - fail) + " 次";
    }

    /** 读取单个整数标量，避免依赖 User 实体字段 */
    private Integer dbScalarInt(String sql, Object... args) {
        Map<String, Object> row = db.one(sql, args);
        if (row == null || row.isEmpty()) {
            return null;
        }
        Object value = row.values().iterator().next();
        return value == null ? null : ((Number) value).intValue();
    }

    /**
     * 记录登录日志，仅含账号、IP、设备摘要、结果与时间，不涉及密码
     * @param username 登录账号
     * @param ip 客户端 IP
     * @param ua 设备摘要
     * @param status 1成功 0失败
     * @param message 失败原因，成功为空
     * @return void
     */
    private void recordLogin(String username, String ip, String ua, int status, String message) {
        try {
            db.insert("INSERT INTO login_log(username, ip, ua, status, message) VALUES (?, ?, ?, ?, ?)",
                    username, ip, ua, status, message);
        } catch (Exception ignored) {
            // 日志记录失败不应阻塞登录主流程
        }
    }

    /**
     * 获取客户端 IP，兼容 Nginx 反向代理
     * @param request HTTP 请求
     * @return 客户端 IP
     */
    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.trim().isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.trim().isEmpty()) {
            return realIp.trim();
        }
        return request.getRemoteAddr() == null ? "" : request.getRemoteAddr();
    }

    /**
     * 截取 User-Agent 摘要，避免超出表字段长度
     * @param request HTTP 请求
     * @return 设备摘要
     */
    private String uaSummary(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        if (ua == null) {
            return "";
        }
        return ua.length() > 500 ? ua.substring(0, 500) : ua;
    }

    /**
     * 用户注册，校验唯一性与密码强度后入库，并直接签发令牌完成登录
     * @param request 注册参数
     * @return 统一响应
     * @example POST /api/web/auth/register {"username":"tom","email":"tom@x.com","password":"RSA密文"}
     */
    @PostMapping("/register")
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();
        if (userMapper.countByUsername(username) > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户名已被占用");
        }
        if (userMapper.countByEmail(email) > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "邮箱已被注册");
        }

        String rawPassword = rsaPasswordCipher.decrypt(request.getPassword());
        if (rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "密码长度不能少于 " + MIN_PASSWORD_LENGTH + " 位");
        }

        String realName = request.getRealName() == null ? "" : request.getRealName().trim();
        String idCard = request.getIdCard() == null ? "" : request.getIdCard().trim().toUpperCase();
        String frontImage = request.getFrontImage() == null ? "" : request.getFrontImage().trim();
        String backImage = request.getBackImage() == null ? "" : request.getBackImage().trim();
        boolean hasIdentity = !realName.isEmpty() || !idCard.isEmpty() || !frontImage.isEmpty() || !backImage.isEmpty();
        if (hasIdentity) {
            if (realName.isEmpty() || idCard.isEmpty() || frontImage.isEmpty() || backImage.isEmpty()) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "请完整上传身份证正反面并填写姓名与身份证号");
            }
            if (!idCard.matches("\\d{17}[\\dX]")) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "身份证号格式不正确");
            }
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setNickname(request.getNickname() == null ? username : request.getNickname().trim());
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);

        if (hasIdentity) {
            double confidence = request.getConfidence() == null ? 0D : request.getConfidence();
            db.insert("INSERT INTO user_identity(user_id, real_name, id_card, front_image, back_image, confidence, status) "
                            + "VALUES (?, ?, ?, ?, ?, ?, 0)",
                    user.getId(), realName, idCard, frontImage, backImage, confidence);
        }

        List<String> roles = Collections.singletonList("ROLE_USER");
        return Result.success(buildAuthData(user, roles));
    }

    /**
     * 退出登录，将当前访问令牌与传入的刷新令牌一并加入黑名单
     * @param authorization Authorization 请求头
     * @param body 可选请求体，含 refreshToken
     * @return 统一响应
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization,
                               @RequestBody(required = false) Map<String, String> body) {
        if (authorization != null && authorization.startsWith(BEARER_PREFIX)) {
            tokenBlacklist.add(authorization.substring(BEARER_PREFIX.length()), TOKEN_EXPIRE_SECONDS);
        }
        if (body != null && body.get("refreshToken") != null && !body.get("refreshToken").isEmpty()) {
            tokenBlacklist.add(body.get("refreshToken"), refreshExpireSeconds);
        }
        return Result.success(null);
    }

    /**
     * 刷新访问令牌，按数据库当前角色重新签发
     * @param body 请求体，包含 refreshToken
     * @return 统一响应
     */
    @PostMapping("/refresh")
    public Result<Map<String, Object>> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body == null ? "" : body.get("refreshToken");
        if (refreshToken == null || refreshToken.isEmpty()
                || tokenBlacklist.contains(refreshToken)
                || !jwtTokenProvider.isValid(refreshToken)) {
            return Result.fail(ResultCode.UNAUTHORIZED.getCode(), "刷新令牌已失效");
        }

        Long userId = jwtTokenProvider.getUserId(refreshToken);
        User user = userMapper.selectById(userId);
        if (user == null || !Integer.valueOf(1).equals(user.getStatus())) {
            return Result.fail(ResultCode.UNAUTHORIZED.getCode(), "账号不可用");
        }
        List<String> roles = Collections.singletonList("ADMIN".equals(user.getRole()) ? "ROLE_ADMIN" : "ROLE_USER");
        return Result.success(Collections.singletonMap("accessToken", jwtTokenProvider.createAccessToken(userId, roles)));
    }

    /**
     * 获取当前登录用户信息
     * @return 统一响应
     */
    @GetMapping("/profile")
    public Result<Map<String, Object>> profile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication == null ? null : authentication.getPrincipal();
        if (!(principal instanceof Long)) {
            return Result.fail(ResultCode.UNAUTHORIZED.getCode(), "未登录");
        }
        User user = userMapper.selectById((Long) principal);
        if (user == null) {
            return Result.fail(ResultCode.UNAUTHORIZED.getCode(), "用户不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("email", user.getEmail());
        data.put("nickname", user.getNickname());
        data.put("avatar", user.getAvatar());
        data.put("role", user.getRole());
        return Result.success(data);
    }

    /**
     * 按用户名或邮箱查找用户
     * @param account 用户名或邮箱
     * @return 用户实体，不存在返回 null
     */
    private User findUserByAccount(String account) {
        User user = userMapper.selectByUsername(account);
        if (user == null && account != null && account.contains("@")) {
            user = userMapper.selectByEmail(account);
        }
        return user;
    }

    /**
     * 组装登录成功返回数据
     * @param user 用户实体
     * @param roles 角色权限列表
     * @return 包含令牌与用户信息的 Map
     */
    private Map<String, Object> buildAuthData(User user, List<String> roles) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("email", user.getEmail());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("role", user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("accessToken", jwtTokenProvider.createAccessToken(user.getId(), roles));
        data.put("refreshToken", jwtTokenProvider.createRefreshToken(user.getId()));
        data.put("userInfo", userInfo);
        return data;
    }
}
