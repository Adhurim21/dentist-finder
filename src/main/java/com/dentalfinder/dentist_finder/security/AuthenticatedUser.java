package com.dentalfinder.dentist_finder.security;

public record AuthenticatedUser(Long id, String email, String role) {
}
