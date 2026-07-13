package api;

public record LoginResponse(String token, String role, String username) {
}
