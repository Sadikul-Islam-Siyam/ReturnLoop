package com.returnloop.security;

/** Authenticated caller, built from JWT claims by JwtAuthenticationFilter. role = "ADMIN" | "SELLER" | "BUYER". */
public record UserPrincipal(Long id, String email, String role) {
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean isSeller() {
        return "SELLER".equals(role);
    }

    public boolean isBuyer() {
        return "BUYER".equals(role);
    }
}
