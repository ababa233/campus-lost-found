package com.campus.lostfound.controller;

import com.campus.lostfound.dto.RegisterForm;
import com.campus.lostfound.dto.ResetPasswordForm;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.service.UserService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (isLoggedIn(authentication)) {
            return "redirect:/";
        }
        return "login";
    }

    @GetMapping("/admin/login")
    public String adminLogin(Authentication authentication) {
        if (isLoggedIn(authentication) && authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) {
            return "redirect:/admin";
        }
        return "admin/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegisterForm());
        }
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@ModelAttribute("form") RegisterForm form,
                             Model model, RedirectAttributes redirectAttributes) {
        try {
            userService.register(form);
            redirectAttributes.addFlashAttribute("registered", true);
            return "redirect:/login?registered";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/forgot-password")
    public String forgotPassword(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new ResetPasswordForm());
        }
        return "forgot";
    }

    @PostMapping("/forgot-password")
    public String doResetPassword(@ModelAttribute("form") ResetPasswordForm form,
                                  Model model, RedirectAttributes redirectAttributes) {
        try {
            userService.resetPassword(form);
            return "redirect:/login?reset";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "forgot";
        }
    }

    private boolean isLoggedIn(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
