package api;
import db.User;

public record UserResponseDTO(Long id, String fullName, String username, String role) {
    public static UserResponseDTO from(User user) {
        return new UserResponseDTO(user.id, user.fullName, user.username, user.role);
    }
}