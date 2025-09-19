package co.edu.eci.blueprints.auth.dto;

public record TokenResponse(String access_token, String token_type, long expires_in) {}
