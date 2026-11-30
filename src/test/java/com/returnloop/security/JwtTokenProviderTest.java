package com.returnloop.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.returnloop.user.entity.Role;
import com.returnloop.user.entity.RoleName;
import com.returnloop.user.entity.User;
import org.junit.jupiter.api.Test;

class JwtTokenProviderTest {

    private static final String TEST_SECRET =
            "cmV0dXJubG9vcC10ZXN0LW9ubHktaG1hYy1rZXktMDEyMzQ1Njc4OWFiY2RlZg==";

    @Test
    void generateToken_thenParse_returnsSameIdEmailAndRole() {
        JwtTokenProvider provider = new JwtTokenProvider(new JwtProperties(TEST_SECRET, 3600000L));
        provider.init();

        User user = new User();
        user.setId(42L);
        user.setEmail("buyer@test.local");
        user.setRole(new Role(RoleName.ROLE_BUYER));

        String token = provider.generateToken(user);

        assertThat(provider.validateToken(token)).isTrue();
        UserPrincipal principal = provider.toPrincipal(token);
        assertThat(principal.id()).isEqualTo(42L);
        assertThat(principal.email()).isEqualTo("buyer@test.local");
        assertThat(principal.role()).isEqualTo("BUYER");
    }

    @Test
    void validateToken_tamperedOrExpired_returnsFalse() {
        JwtTokenProvider provider = new JwtTokenProvider(new JwtProperties(TEST_SECRET, 3600000L));
        provider.init();

        User user = new User();
        user.setId(7L);
        user.setEmail("seller@test.local");
        user.setRole(new Role(RoleName.ROLE_SELLER));

        String validToken = provider.generateToken(user);
        char last = validToken.charAt(validToken.length() - 1);
        String tamperedToken = validToken.substring(0, validToken.length() - 1) + (last == 'a' ? 'b' : 'a');

        assertThat(provider.validateToken(tamperedToken)).isFalse();

        JwtTokenProvider expiredProvider = new JwtTokenProvider(new JwtProperties(TEST_SECRET, -1000L));
        expiredProvider.init();
        String expiredToken = expiredProvider.generateToken(user);

        assertThat(provider.validateToken(expiredToken)).isFalse();
    }
}
