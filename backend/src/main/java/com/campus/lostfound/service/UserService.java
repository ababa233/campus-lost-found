package com.campus.lostfound.service;

import com.campus.lostfound.dto.RegisterForm;
import com.campus.lostfound.dto.ResetPasswordForm;
import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.entity.Role;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.exception.NotFoundException;
import com.campus.lostfound.repository.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 账号业务：注册、登录认证、找回密码与后台用户管理。
 */
@Service
public class UserService implements UserDetailsService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,20}$");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("账号或密码错误"));
        return User.withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .disabled(!user.isEnabled())
                .build();
    }

    @Transactional
    public AppUser register(RegisterForm form) {
        String username = trim(form.getUsername());
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new BusinessException("用户名需为 3-20 位字母、数字或下划线");
        }
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("用户名「" + username + "」已被注册，请更换一个");
        }

        String displayName = trim(form.getDisplayName());
        if (displayName.isEmpty()) {
            displayName = username;
        }
        if (displayName.length() > 30) {
            throw new BusinessException("显示名称不超过 30 个字符");
        }

        String email = trim(form.getEmail()).toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new BusinessException("请输入正确的邮箱地址");
        }
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("该邮箱已被注册，请直接登录或找回密码");
        }

        String password = form.getPassword() == null ? "" : form.getPassword();
        if (password.length() < 6 || password.length() > 50) {
            throw new BusinessException("密码长度需为 6-50 位");
        }
        if (!password.equals(form.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        String question = trim(form.getSecurityQuestion());
        if (question.isEmpty() || question.length() > 60) {
            throw new BusinessException("请选择找回密码的安全问题");
        }
        String answer = trim(form.getSecurityAnswer());
        if (answer.isEmpty() || answer.length() > 60) {
            throw new BusinessException("安全问题答案不能为空，且不超过 60 个字符");
        }

        AppUser user = new AppUser();
        user.setUsername(username);
        user.setDisplayName(displayName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setSecurityQuestion(question);
        user.setSecurityAnswer(passwordEncoder.encode(normalizeAnswer(answer)));
        user.setRole(Role.USER);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    @Transactional
    public void resetPassword(ResetPasswordForm form) {
        String identifier = trim(form.getIdentifier());
        if (identifier.isEmpty()) {
            throw new BusinessException("请输入需要找回密码的账号或邮箱");
        }
        AppUser user = userRepository.findByUsername(identifier)
                .or(() -> userRepository.findByEmail(identifier.toLowerCase(Locale.ROOT)))
                .orElseThrow(() -> new BusinessException("账号或邮箱不存在"));

        if (user.getSecurityQuestion() == null || user.getSecurityAnswer() == null) {
            throw new BusinessException("该账号未设置安全问题，请联系管理员重置密码");
        }
        String answer = form.getSecurityAnswer();
        if (answer == null || !passwordEncoder.matches(normalizeAnswer(answer), user.getSecurityAnswer())) {
            throw new BusinessException("安全问题答案不正确");
        }

        String newPassword = form.getNewPassword() == null ? "" : form.getNewPassword();
        if (newPassword.length() < 6 || newPassword.length() > 50) {
            throw new BusinessException("新密码长度需为 6-50 位");
        }
        if (!newPassword.equals(form.getConfirmPassword())) {
            throw new BusinessException("两次输入的新密码不一致");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<AppUser> findAll() {
        return userRepository.findAllByOrderByCreatedAtDescIdDesc();
    }

    @Transactional(readOnly = true)
    public AppUser getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("用户不存在，id=" + id));
    }

    @Transactional(readOnly = true)
    public AppUser findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("用户不存在：" + username));
    }

    @Transactional
    public void toggleEnabled(Long id, String operatorUsername) {
        AppUser user = getById(id);
        if (user.getUsername().equals(operatorUsername)) {
            throw new BusinessException("不能停用当前登录的管理员账号");
        }
        if (user.getRole() == Role.ADMIN && user.isEnabled()
                && userRepository.countByRoleAndEnabledTrue(Role.ADMIN) <= 1) {
            throw new BusinessException("至少需要保留一个可用的管理员账号");
        }
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public long userCount() {
        return userRepository.countByRole(Role.USER);
    }

    @Transactional(readOnly = true)
    public long enabledCount() {
        return userRepository.countByEnabledTrue();
    }

    @Transactional(readOnly = true)
    public long adminCount() {
        return userRepository.countByRole(Role.ADMIN);
    }

    private String trim(String text) {
        return text == null ? "" : text.trim();
    }

    private String normalizeAnswer(String answer) {
        return answer == null ? "" : answer.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
    }
}
