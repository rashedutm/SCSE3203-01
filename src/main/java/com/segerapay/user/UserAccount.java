package com.segerapay.user;

import com.segerapay.common.auth.Role;

public record UserAccount(
        String id,
        String name,
        String email,
        String phone,
        Role role,
        boolean active,
        String password
) {
}
