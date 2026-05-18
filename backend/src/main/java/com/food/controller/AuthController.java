package com.food.controller;

import com.food.dto.LoginRequest;
import com.food.dto.LoginResponse;
import com.food.dto.RegisterRequest;
import com.food.dto.Result;
import com.food.entity.User;
import com.food.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证控制器
 */
@Tag(name = "认证管理", description = "用户登录注册相关接口")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<LoginResponse.UserInfo> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User user = userService.register(request);
            logger.info("用户注册成功: {}", user.getUsername());
            return Result.success("注册成功", LoginResponse.UserInfo.fromUser(user));
        } catch (Exception e) {
            logger.error("用户注册失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.login(request);
            logger.info("用户登录成功: {}", request.getUsername());
            return Result.success("登录成功", response);
        } catch (Exception e) {
            logger.error("用户登录失败: {}", e.getMessage());
            return Result.error("用户名或密码错误");
        }
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/me")
    public Result<LoginResponse.UserInfo> getCurrentUser() {
        User user = userService.getCurrentUser();
        if (user == null) {
            return Result.unauthorized();
        }
        return Result.success(LoginResponse.UserInfo.fromUser(user));
    }

    @Operation(summary = "修改用户信息")
    @PutMapping("/me")
    public Result<LoginResponse.UserInfo> updateCurrentUser(@RequestBody User updateUser) {
        try {
            User currentUser = userService.getCurrentUser();
            if (currentUser == null) {
                return Result.unauthorized();
            }

            if (updateUser.getNickname() != null) {
                currentUser.setNickname(updateUser.getNickname());
            }
            if (updateUser.getEmail() != null) {
                currentUser.setEmail(updateUser.getEmail());
            }
            if (updateUser.getPhone() != null) {
                currentUser.setPhone(updateUser.getPhone());
            }
            if (updateUser.getAvatar() != null) {
                currentUser.setAvatar(updateUser.getAvatar());
            }

            User user = userService.updateUser(currentUser);
            return Result.success("修改成功", LoginResponse.UserInfo.fromUser(user));
        } catch (Exception e) {
            logger.error("修改用户信息失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
