package com.blog.controller.web;

import com.blog.common.BusinessException;
import com.blog.common.Result;
import com.blog.common.ResultCode;
import com.blog.dto.LoginRequest;
import com.blog.dto.RegisterRequest;
import com.blog.entity.User;
import com.blog.mapper.UserMapper;
import com.blog.security.JwtTokenProvider;
import com.blog.security.RsaPasswordCipher;
import com.blog.security.TokenBlacklist;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklist tokenBlacklist;
    private final RsaPasswordCipher rsaPasswordCipher;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public AuthController(AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider,
                          TokenBlacklist tokenBlacklist, RsaPasswordCipher rsaPasswordCipher,
                          PasswordEncoder passwordEncoder, UserMapper userMapper) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.tokenBlacklist = tokenBlacklist;
        this.rsaPasswordCipher = rsaPasswordCipher;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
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
     * 用户登录，密码为 RSA 密文，解密后校验并返回令牌与用户信息
     * @param request 登录参数
     * @return 统一响应
     * @example POST /api/web/auth/login {"username":"admin","password":"RSA密文"}
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        String rawPassword = rsaPasswordCipher.decrypt(request.getPassword());
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), rawPassword));
        } catch (org.springframework.security.core.AuthenticationException e) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户名或密码错误");
        }
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        User user = findUserByAccount(request.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户不存在");
        }
        return Result.success(buildAuthData(user, roles));
    }

    /**
     * 用户注册，校验唯一性与密码强度后入库，并直接签发令牌完成登录
     * @param request 注册参数
     * @return 统一响应
     * @example POST /api/web/auth/register {"username":"tom","email":"tom@x.com","password":"RSA密文"}
     */
    @PostMapping("/register")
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

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setNickname(request.getNickname() == null ? username : request.getNickname().trim());
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);

        List<String> roles = Collections.singletonList("ROLE_USER");
        return Result.success(buildAuthData(user, roles));
    }

    /**
     * 退出登录，将当前令牌加入黑名单
     * @param authorization Authorization 请求头
     * @return 统一响应
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization != null && authorization.startsWith(BEARER_PREFIX)) {
            tokenBlacklist.add(authorization.substring(BEARER_PREFIX.length()), TOKEN_EXPIRE_SECONDS);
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
