package com.example.tourismguideweb.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.tourismguideweb.common.BusinessException;
import com.example.tourismguideweb.dto.LoginDTO;
import com.example.tourismguideweb.dto.RegisterDTO;
import com.example.tourismguideweb.entity.User;
import com.example.tourismguideweb.mapper.UserMapper;
import com.example.tourismguideweb.service.AuthService;
import com.example.tourismguideweb.util.JwtUtil;
import com.example.tourismguideweb.util.SmsUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final SmsUtil smsUtil;

    /** 验证码内存存储 (phone -> code) */
    private final ConcurrentHashMap<String, String> codeStore = new ConcurrentHashMap<>();

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, loginDTO.getUsername()));
        if (user == null) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException(400, "账号审核中，请等待管理员审核");
        }
        if (user.getStatus() == 2) {
            throw new BusinessException(400, "账号已被禁用");
        }
        String encrypted = DigestUtil.md5Hex(loginDTO.getPassword());
        if (!encrypted.equals(user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRoleType());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("roleType", user.getRoleType());
        result.put("avatar", user.getAvatar());
        return result;
    }

    @Override
    public void register(RegisterDTO dto) {
        // 验证码校验
        if (dto.getVerifyCode() == null || dto.getVerifyCode().isEmpty()) {
            throw new BusinessException(400, "请输入验证码");
        }
        String savedCode = codeStore.get(dto.getPhone());
        if (savedCode == null || !savedCode.equals(dto.getVerifyCode())) {
            throw new BusinessException(400, "验证码错误或已过期");
        }

        User exist = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (exist != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(DigestUtil.md5Hex(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setRoleType(dto.getRoleType());
        // 游客直接通过，向导和商家需要审核
        user.setStatus("TOURIST".equals(dto.getRoleType()) ? 1 : 0);
        userMapper.insert(user);

        // 注册成功后清除验证码
        codeStore.remove(dto.getPhone());
    }

    @Override
    public void sendVerifyCode(String phone) {
        String code = String.format("%06d", new Random().nextInt(1000000));
        codeStore.put(phone, code);
        smsUtil.sendVerifyCode(phone, code);
    }

    @Override
    public Map<String, Object> getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("phone", user.getPhone());
        result.put("email", user.getEmail());
        result.put("avatar", user.getAvatar());
        result.put("roleType", user.getRoleType());
        result.put("status", user.getStatus());
        return result;
    }

    @Override
    public void updateNickname(Long userId, String nickname) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException(404, "用户不存在");
        user.setNickname(nickname);
        userMapper.updateById(user);
    }
}
