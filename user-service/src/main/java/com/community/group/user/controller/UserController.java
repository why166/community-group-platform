package com.community.group.user.controller;

import com.community.group.common.result.Result;
import com.community.group.user.dto.UserLoginDTO;
import com.community.group.user.dto.UserRegisterDTO;
import com.community.group.user.service.UserService;
import com.community.group.user.vo.LoginVO;
import com.community.group.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 * 提供用户注册、登录、信息管理等接口
 *
 * @author community-group
 * @since 1.0.0
 */
@Tag(name = "用户管理", description = "用户注册、登录、信息管理等接口")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户注册
     */
    @Operation(summary = "用户注册", description = "新用户注册账号")
    @PostMapping("/register")
    public Result<Long> register(@Valid @RequestBody UserRegisterDTO dto) {
        Long userId = userService.register(dto);
        return Result.success(userId, "注册成功");
    }

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录", description = "用户登录获取令牌")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody UserLoginDTO dto) {
        LoginVO loginVO = userService.login(dto);
        return Result.success(loginVO, "登录成功");
    }

    /**
     * 刷新令牌
     */
    @Operation(summary = "刷新令牌", description = "使用刷新令牌获取新的访问令牌")
    @PostMapping("/refresh-token")
    public Result<LoginVO> refreshToken(
            @Parameter(description = "刷新令牌") @RequestParam(value = "refreshToken") String refreshToken) {
        LoginVO loginVO = userService.refreshToken(refreshToken);
        return Result.success(loginVO);
    }

    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取用户信息", description = "根据用户ID获取用户信息")
    @GetMapping("/{userId}")
    public Result<UserVO> getUserInfo(
            @Parameter(description = "用户ID") @PathVariable("userId") Long userId) {
        UserVO userVO = userService.getUserInfo(userId);
        return Result.success(userVO);
    }

    /**
     * 更新用户信息
     */
    @Operation(summary = "更新用户信息", description = "更新用户昵称、头像等信息")
    @PutMapping("/{userId}")
    public Result<Void> updateUserInfo(
            @Parameter(description = "用户ID") @PathVariable("userId") Long userId,
            @Parameter(description = "昵称") @RequestParam(value = "nickname", required = false) String nickname,
            @Parameter(description = "头像") @RequestParam(value = "avatar", required = false) String avatar,
            @Parameter(description = "性别") @RequestParam(value = "gender", required = false) Integer gender) {
        userService.updateUserInfo(userId, nickname, avatar, gender);
        return Result.success(null, "更新成功");
    }

    /**
     * 修改密码
     */
    @Operation(summary = "修改密码", description = "修改用户密码")
    @PutMapping("/{userId}/password")
    public Result<Void> changePassword(
            @Parameter(description = "用户ID") @PathVariable("userId") Long userId,
            @Parameter(description = "原密码") @RequestParam(value = "oldPassword") String oldPassword,
            @Parameter(description = "新密码") @RequestParam(value = "newPassword") String newPassword) {
        userService.changePassword(userId, oldPassword, newPassword);
        return Result.success(null, "密码修改成功");
    }

    /**
     * 退出登录
     */
    @Operation(summary = "退出登录", description = "用户退出登录")
    @PostMapping("/{userId}/logout")
    public Result<Void> logout(
            @Parameter(description = "用户ID") @PathVariable("userId") Long userId) {
        userService.logout(userId);
        return Result.success(null, "退出成功");
    }
}
