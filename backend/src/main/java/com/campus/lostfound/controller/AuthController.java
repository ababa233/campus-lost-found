package com.campus.lostfound.controller;

import com.campus.lostfound.dto.AuthResponse;
import com.campus.lostfound.dto.LoginRequest;
import com.campus.lostfound.dto.RegisterForm;
import com.campus.lostfound.dto.ResetPasswordForm;
import com.campus.lostfound.dto.UserView;
import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.security.JwtService;
import com.campus.lostfound.service.UserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager,
                          UserService userService, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterForm form) {
        AppUser user = userService.register(form);
        return Map.of("message", "注册成功", "user", UserView.of(user));
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        AppUser user = userService.findByUsername(authentication.getName());
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, UserView.of(user));
    }

    @PostMapping("/forgot-password")
    public Map<String, Object> forgotPassword(@RequestBody ResetPasswordForm form) {
        userService.resetPassword(form);
        return Map.of("message", "密码已重置，请使用新密码登录");
    }

    @GetMapping("/me")
    public UserView me(Authentication authentication) {
        return UserView.of(userService.findByUsername(authentication.getName()));
    }
}
