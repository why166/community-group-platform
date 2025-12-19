package com.community.group.user.service;

import com.community.group.user.dto.UserLoginDTO;
import com.community.group.user.dto.UserRegisterDTO;
import com.community.group.user.vo.LoginVO;
import com.community.group.user.vo.UserVO;

/**
 * 用户服务接口
 *
 * @author community-group
 * @since 1.0.0
 */
public interface UserService {

    /**
     * 用户注册
     *
     * @param dto 注册参数
     * @return 用户ID
     */
    Long register(UserRegisterDTO dto);

    /**
     * 用户登录
     *
     * @param dto 登录参数
     * @return 登录响应
     */
    LoginVO login(UserLoginDTO dto);

    /**
     * 刷新令牌
     *
     * @param refreshToken 刷新令牌
     * @return 登录响应
     */
    LoginVO refreshToken(String refreshToken);

    /**
     * 获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserVO getUserInfo(Long userId);

    /**
     * 根据用户名获取用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    UserVO getByUsername(String username);

    /**
     * 根据手机号获取用户
     *
     * @param phone 手机号
     * @return 用户信息
     */
    UserVO getByPhone(String phone);

    /**
     * 更新用户信息
     *
     * @param userId   用户ID
     * @param nickname 昵称
     * @param avatar   头像
     * @param gender   性别
     */
    void updateUserInfo(Long userId, String nickname, String avatar, Integer gender);

    /**
     * 修改密码
     *
     * @param userId      用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 退出登录
     *
     * @param userId 用户ID
     */
    void logout(Long userId);
}
