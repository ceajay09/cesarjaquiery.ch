package com.example.myproject.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import com.example.myproject.model.Account;
import com.example.myproject.repository.AccountRepository;
import com.example.myproject.util.TokenUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AccountServiceTest {

    @Test
    void registrationStoresAnEncodedPassword() {
        AccountRepository repository = mock(AccountRepository.class);
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        AccountService service = new AccountService(repository, mock(TokenUtil.class), passwordEncoder);
        Account account = new Account();
        when(repository.findByEmail("user@example.test")).thenReturn(null, account);

        service.registerUser(Map.of(
                "email", "user@example.test",
                "password", "test-password",
                "firstName", "Test",
                "lastName", "User"));

        ArgumentCaptor<Account> saved = ArgumentCaptor.forClass(Account.class);
        verify(repository).save(saved.capture());
        assertNotEquals("test-password", saved.getValue().getPassword());
        assertTrue(passwordEncoder.matches("test-password", saved.getValue().getPassword()));
    }

    @Test
    void successfulLoginMigratesLegacyPlaintextPassword() {
        AccountRepository repository = mock(AccountRepository.class);
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        AccountService service = new AccountService(repository, mock(TokenUtil.class), passwordEncoder);
        Account account = new Account();
        account.setEmail("user@example.test");
        account.setPassword("legacy-password");
        when(repository.findByEmail("user@example.test")).thenReturn(account);

        boolean matches = service.passwordMatchesAndUpgrade(account, "legacy-password");

        assertTrue(matches);
        assertTrue(passwordEncoder.matches("legacy-password", account.getPassword()));
        verify(repository).save(account);
    }

    @Test
    void accountJsonOmitsPassword() throws Exception {
        Account account = new Account();
        account.setPassword("not-a-real-credential");

        String json = new ObjectMapper().writeValueAsString(account);

        assertFalse(json.contains("\"password\""));
    }
}
