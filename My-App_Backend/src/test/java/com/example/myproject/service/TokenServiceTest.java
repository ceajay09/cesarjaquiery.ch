package com.example.myproject.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TokenServiceTest {

    @Test
    void createsAndValidatesSignedToken() {
        String token = TokenService.createToken("user@example.test");

        assertNotNull(token);
        assertTrue(TokenService.isValidToken(token));
        assertTrue(new TokenService().validateToken(token, "user@example.test"));
        assertFalse(new TokenService().validateToken(token, "other@example.test"));
    }
}
