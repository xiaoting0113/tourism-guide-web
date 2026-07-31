package com.example.tourismguideweb.controller;

import com.example.tourismguideweb.common.Result;
import com.example.tourismguideweb.dto.LoginDTO;
import com.example.tourismguideweb.dto.RegisterDTO;
import com.example.tourismguideweb.service.AuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@Api(tags = "认证接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @ApiOperation("登录")
    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginDTO loginDTO) {
        return Result.success(authService.login(loginDTO));
    }

    @ApiOperation("注册")
    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO registerDTO) {
        authService.register(registerDTO);
        return Result.success("注册成功");
    }

    @ApiOperation("发送验证码")
    @PostMapping("/send-code")
    public Result<?> sendCode(@RequestParam String phone) {
        authService.sendVerifyCode(phone);
        return Result.success("验证码已发送");
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/info")
    public Result<?> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(authService.getUserInfo(userId));
    }

    @ApiOperation("更新昵称")
    @PutMapping("/nickname")
    public Result<?> updateNickname(@RequestParam String nickname, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        authService.updateNickname(userId, nickname);
        return Result.success("昵称已更新");
    }
}
