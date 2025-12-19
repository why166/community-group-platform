package com.community.group.user.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.community.group.common.exception.BusinessException;
import com.community.group.common.util.RedisUtil;
import com.community.group.user.dto.UserLoginDTO;
import com.community.group.user.dto.UserRegisterDTO;
import com.community.group.user.entity.User;
import com.community.group.user.mapper.UserMapper;
import com.community.group.user.service.UserService;
import com.community.group.user.util.JwtUtil;
import com.community.group.user.vo.LoginVO;
import com.community.group.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户服务实现类
 *
 * @author community-group
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final RedisUtil redisUtil;

    private static final String USER_TOKEN_PREFIX = "user:token:";

    /**
     * 用户注册
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long register(UserRegisterDTO dto) {
        log.info("用户注册: username={}, phone={}", dto.getUsername(), dto.getPhone());

        // 校验密码一致性
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次密码输入不一致");
        }

        // 校验用户名是否已存在
        LambdaQueryWrapper<User> usernameWrapper = new LambdaQueryWrapper<>();
        usernameWrapper.eq(User::getUsername, dto.getUsername());
        if (userMapper.selectCount(usernameWrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 校验手机号是否已存在
        LambdaQueryWrapper<User> phoneWrapper = new LambdaQueryWrapper<>();
        phoneWrapper.eq(User::getPhone, dto.getPhone());
        if (userMapper.selectCount(phoneWrapper) > 0) {
            throw new BusinessException("手机号已注册");
        }

        // 创建用户
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setAvatar("https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png");
        user.setGender(0);
        user.setUserType(0); // 普通用户
        user.setStatus(1); // 正常

        userMapper.insert(user);
        log.info("用户注册成功: userId={}", user.getId());
        return user.getId();
    }

    /**
     * 用户登录
     */
    @Override
    public LoginVO login(UserLoginDTO dto) {
        log.info("用户登录: username={}", dto.getUsername());

        // 查询用户（支持用户名或手机号登录）
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername())
               .or()
               .eq(User::getPhone, dto.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 校验状态
        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }

        // 校验密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }

        // 更新登录信息
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 生成令牌
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        // 缓存令牌
        redisUtil.set(USER_TOKEN_PREFIX + user.getId(), accessToken, jwtUtil.getExpirationSeconds());

        // 构建响应
        LoginVO loginVO = new LoginVO();
        loginVO.setAccessToken(accessToken);
        loginVO.setRefreshToken(refreshToken);
        loginVO.setExpiresIn(jwtUtil.getExpirationSeconds());
        loginVO.setUserInfo(convertToVO(user));

        log.info("用户登录成功: userId={}", user.getId());
        return loginVO;
    }

    /**
     * 刷新令牌
     */
    @Override
    public LoginVO refreshToken(String refreshToken) {
        // 验证刷新令牌
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new BusinessException("刷新令牌无效或已过期");
        }

        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() != 1) {
            throw new BusinessException("用户不存在或已被禁用");
        }

        // 生成新令牌
        String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername());
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getId());

        // 更新缓存
        redisUtil.set(USER_TOKEN_PREFIX + user.getId(), newAccessToken, jwtUtil.getExpirationSeconds());

        LoginVO loginVO = new LoginVO();
        loginVO.setAccessToken(newAccessToken);
        loginVO.setRefreshToken(newRefreshToken);
        loginVO.setExpiresIn(jwtUtil.getExpirationSeconds());
        loginVO.setUserInfo(convertToVO(user));

        return loginVO;
    }

    /**
     * 获取用户信息
     */
    @Override
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToVO(user);
    }

    /**
     * 根据用户名获取用户
     */
    @Override
    public UserVO getByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);
        return user != null ? convertToVO(user) : null;
    }

    /**
     * 根据手机号获取用户
     */
    @Override
    public UserVO getByPhone(String phone) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        User user = userMapper.selectOne(wrapper);
        return user != null ? convertToVO(user) : null;
    }

    /**
     * 更新用户信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(Long userId, String nickname, String avatar, Integer gender) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (nickname != null) {
            user.setNickname(nickname);
        }
        if (avatar != null) {
            user.setAvatar(avatar);
        }
        if (gender != null) {
            user.setGender(gender);
        }

        userMapper.updateById(user);
        log.info("更新用户信息成功: userId={}", userId);
    }

    /**
     * 修改密码
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 校验旧密码
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }

        // 更新密码
        user.setPassword(BCrypt.hashpw(newPassword));
        userMapper.updateById(user);

        // 清除令牌缓存，强制重新登录
        redisUtil.delete(USER_TOKEN_PREFIX + userId);

        log.info("修改密码成功: userId={}", userId);
    }

    /**
     * 退出登录
     */
    @Override
    public void logout(Long userId) {
        redisUtil.delete(USER_TOKEN_PREFIX + userId);
        log.info("用户退出登录: userId={}", userId);
    }

    /**
     * 转换为VO
     */
    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        vo.setUserTypeDesc(getUserTypeDesc(user.getUserType()));
        vo.setStatusDesc(user.getStatus() == 1 ? "正常" : "禁用");
        return vo;
    }

    /**
     * 获取用户类型描述
     */
    private String getUserTypeDesc(Integer userType) {
        return switch (userType) {
            case 0 -> "普通用户";
            case 1 -> "团长";
            case 2 -> "管理员";
            default -> "未知";
        };
    }
}
