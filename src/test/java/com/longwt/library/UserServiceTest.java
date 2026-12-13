package com.longwt.library;

import com.longwt.library.dto.RegistrationForm;
import com.longwt.library.entity.UserAccount;
import com.longwt.library.exception.BusinessException;
import com.longwt.library.repository.UserAccountRepository;
import com.longwt.library.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceTest {
    @Autowired UserService users;
    @Autowired UserAccountRepository repository;
    @Autowired PasswordEncoder encoder;

    @Test
    void registrationHashesPasswordAndPersistsReader() {
        UserAccount saved = users.register(form("newreader", "newreader@example.com"));
        assertNotNull(saved.getId());
        assertNotEquals("TestPass!234", saved.getPassword());
        assertTrue(encoder.matches("TestPass!234", saved.getPassword()));
        assertEquals("READER", saved.getRole().name());
    }

    @Test
    void registrationRejectsDuplicateUsername() {
        users.register(form("sameuser", "first@example.com"));
        RegistrationForm duplicate = form("sameuser", "second@example.com");
        BusinessException error = assertThrows(BusinessException.class, () -> users.register(duplicate));
        assertEquals("用户名已被使用", error.getMessage());
    }

    @Test
    void registrationRejectsMismatchedPasswords() {
        RegistrationForm form = form("readerx", "readerx@example.com");
        form.setConfirmPassword("Different!234");
        assertThrows(BusinessException.class, () -> users.register(form));
        assertFalse(repository.existsByUsername("readerx"));
    }

    private RegistrationForm form(String username, String email) {
        RegistrationForm form = new RegistrationForm();
        form.setUsername(username); form.setDisplayName("测试读者"); form.setEmail(email);
        form.setPassword("TestPass!234"); form.setConfirmPassword("TestPass!234");
        return form;
    }
}
