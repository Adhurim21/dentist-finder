package com.dentalfinder.dentist_finder.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AuthUtils {

    private AuthUtils() {
    }

    public static AuthenticatedUser currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new AccessDeniedException("Authentication required");
        }
        return user;
    }

    public static void requireSelf(String expectedRole, Long resourceId) {
        AuthenticatedUser user = currentUser();
        if (!expectedRole.equalsIgnoreCase(user.role()) || !resourceId.equals(user.id())) {
            throw new AccessDeniedException("You do not have permission to access this resource");
        }
    }
}
