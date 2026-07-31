package com.example.tourismguideweb.service;

import com.example.tourismguideweb.dto.LoginDTO;
import com.example.tourismguideweb.dto.RegisterDTO;

import java.util.Map;

public interface AuthService {

    Map<String, Object> login(LoginDTO loginDTO);

    void register(RegisterDTO registerDTO);

    void sendVerifyCode(String phone);

    Map<String, Object> getUserInfo(Long userId);

    void updateNickname(Long userId, String nickname);
}
