package com.example.myproject.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.example.myproject.model.Account;
import com.example.myproject.repository.AccountRepository;
import com.example.myproject.repository.BlogRepository;
import com.example.myproject.service.AccountService;
import com.example.myproject.service.BlogService;
import com.example.myproject.service.PDFService;
import com.example.myproject.util.TokenUtil;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class RequestHandlerAccountAccessTest {

    @Test
    void accountLookupRequiresBearerToken() {
        RequestHandler handler = createHandler(mock(AccountRepository.class), mock(TokenUtil.class));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> handler.getAccountById("account-1", null));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
    }

    @Test
    void accountLookupRejectsOtherUsers() {
        AccountRepository repository = mock(AccountRepository.class);
        TokenUtil tokenUtil = mock(TokenUtil.class);
        Account requester = account("account-1");
        Account other = account("account-2");
        when(tokenUtil.getAccountFromToken("Bearer test-token")).thenReturn(requester);
        when(repository.findById("account-2")).thenReturn(Optional.of(other));
        RequestHandler handler = createHandler(repository, tokenUtil);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> handler.getAccountById("account-2", "Bearer test-token"));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
    }

    @Test
    void accountLookupReturnsOnlyTheAuthenticatedUsersAccount() {
        AccountRepository repository = mock(AccountRepository.class);
        TokenUtil tokenUtil = mock(TokenUtil.class);
        Account account = account("account-1");
        when(tokenUtil.getAccountFromToken("Bearer test-token")).thenReturn(account);
        when(repository.findById("account-1")).thenReturn(Optional.of(account));
        RequestHandler handler = createHandler(repository, tokenUtil);

        assertSame(account, handler.getAccountById("account-1", "Bearer test-token"));
    }

    private static Account account(String id) {
        Account account = new Account();
        account.setID(id);
        return account;
    }

    private static RequestHandler createHandler(AccountRepository accounts, TokenUtil tokens) {
        return new RequestHandler(
                accounts,
                mock(AccountService.class),
                mock(BlogRepository.class),
                mock(PDFService.class),
                mock(BlogService.class),
                tokens);
    }
}
