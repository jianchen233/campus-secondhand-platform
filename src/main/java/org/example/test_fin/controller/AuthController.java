package org.example.test_fin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.test_fin.common.*;
import org.example.test_fin.dto.*;
import org.example.test_fin.entity.User;
import org.example.test_fin.mapper.UserMapper;
import org.example.test_fin.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper; this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public Result<?> register(@Validated @RequestBody RegisterDTO dto) {
        String username = dto.getUsername() == null ? "" : dto.getUsername().trim();
        if (username.length() < 3 || username.length() > 30) throw new BusinessException(400, "用户名长度应为3-30位");
        if (dto.getPassword() == null || dto.getPassword().length() < 6) throw new BusinessException(400, "密码至少6位");
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, username)) > 0)
            throw new BusinessException(409, "用户名已存在");
        String role = dto.getRole() == null ? Constants.ROLE_BUYER : dto.getRole().toUpperCase();
        if (!Constants.ROLE_BUYER.equals(role) && !Constants.ROLE_SELLER.equals(role)) throw new BusinessException(400, "角色只能是买家或卖家");
        User user = new User();
        user.setUsername(username); user.setNickname(username); user.setPassword(encoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone()); user.setRole(role); user.setStatus(Constants.USER_NORMAL);
        user.setCreateTime(LocalDateTime.now()); userMapper.insert(user);
        return Result.ok();
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()).last("LIMIT 1"));
        if (user == null || !encoder.matches(dto.getPassword(), user.getPassword())) throw new BusinessException(401, "用户名或密码错误");
        if (user.getStatus() == Constants.USER_BANNED) throw new BusinessException(403, "账号已被封禁");
        if (user.getStatus() == Constants.USER_PENDING) throw new BusinessException(403, "账号正在等待管理员审核");
        String token = jwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token); data.put("user", safeUser(user));
        return Result.ok(data);
    }

    @GetMapping("/me")
    public Result<User> me() {
        User user = userMapper.selectById(UserContext.getUserId());
        if (user == null) throw new BusinessException(401, "用户不存在");
        return Result.ok(safeUser(user));
    }

    @PutMapping("/profile")
    public Result<User> profile(@RequestBody Map<String, String> body) {
        User user = userMapper.selectById(UserContext.getUserId());
        if (user == null) throw new BusinessException(404, "用户不存在");
        String phone = body.get("phone");
        if (phone != null && !phone.isBlank() && !phone.matches("^1\\d{10}$")) throw new BusinessException(400, "手机号格式不正确");
        user.setPhone(phone);
        if (body.containsKey("nickname")) {
            String nickname = body.get("nickname") == null ? "" : body.get("nickname").trim();
            if (nickname.length() > 50) throw new BusinessException(400, "昵称最多50字");
            user.setNickname(nickname.isBlank() ? user.getUsername() : nickname);
        }
        if (body.containsKey("avatar")) user.setAvatar(body.get("avatar"));
        if (body.containsKey("campus")) user.setCampus(body.get("campus"));
        if (body.containsKey("bio")) {
            String bio = body.get("bio");
            if (bio != null && bio.length() > 255) throw new BusinessException(400, "个人简介最多255字");
            user.setBio(bio);
        }
        userMapper.updateById(user);
        return Result.ok(safeUser(user));
    }

    @PutMapping("/password")
    public Result<?> password(@RequestBody Map<String, String> body) {
        User user = userMapper.selectById(UserContext.getUserId());
        if (user == null || !encoder.matches(body.getOrDefault("oldPassword", ""), user.getPassword()))
            throw new BusinessException(400, "原密码错误");
        String next = body.getOrDefault("newPassword", "");
        if (next.length() < 6) throw new BusinessException(400, "新密码至少6位");
        user.setPassword(encoder.encode(next)); userMapper.updateById(user);
        return Result.ok();
    }

    private User safeUser(User user) {
        User copy = new User();
        copy.setId(user.getId()); copy.setUsername(user.getUsername()); copy.setNickname(user.getNickname());
        copy.setAvatar(user.getAvatar()); copy.setRole(user.getRole()); copy.setPhone(user.getPhone());
        copy.setCampus(user.getCampus()); copy.setBio(user.getBio()); copy.setStatus(user.getStatus());
        copy.setCreateTime(user.getCreateTime());
        return copy;
    }
}