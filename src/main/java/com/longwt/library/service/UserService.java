package com.longwt.library.service;

import com.longwt.library.dto.RegistrationForm;
import com.longwt.library.entity.Role;
import com.longwt.library.entity.UserAccount;
import com.longwt.library.exception.BusinessException;
import com.longwt.library.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * AI辅助：Kimi生成注册与用户查询初稿；密码哈希和重复注册场景已经单元测试验证。
 */
@Service
public class UserService implements UserDetailsService {
    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    public UserService(UserAccountRepository users, PasswordEncoder passwordEncoder) {
        this.users = users; this.passwordEncoder = passwordEncoder;
    }
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount account = users.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在"));
        return User.withUsername(account.getUsername()).password(account.getPassword())
                .roles(account.getRole().name()).disabled(!account.isEnabled()).build();
    }
    @Transactional
    public UserAccount register(RegistrationForm form) {
        String username = form.getUsername().trim();
        String email = form.getEmail().trim().toLowerCase();
        if (!form.getPassword().equals(form.getConfirmPassword())) throw new BusinessException("两次输入的密码不一致");
        if (users.existsByUsername(username)) throw new BusinessException("用户名已被使用");
        if (users.existsByEmail(email)) throw new BusinessException("邮箱已被注册");
        UserAccount account = new UserAccount();
        account.setUsername(username); account.setEmail(email); account.setDisplayName(form.getDisplayName().trim());
        account.setPassword(passwordEncoder.encode(form.getPassword())); account.setRole(Role.READER);
        return users.save(account);
    }
    public UserAccount getByUsername(String username) {
        return users.findByUsername(username).orElseThrow(() -> new BusinessException("用户不存在"));
    }
    public UserAccount getById(Long id) { return users.findById(id).orElseThrow(() -> new BusinessException("用户不存在")); }
    public List<UserAccount> findAll() { return users.findAll(); }
    @Transactional
    public void setEnabled(Long id, boolean enabled) {
        UserAccount account = getById(id);
        if (account.getRole() == Role.ADMIN) throw new BusinessException("不能停用管理员账户");
        account.setEnabled(enabled); users.save(account);
    }
}
