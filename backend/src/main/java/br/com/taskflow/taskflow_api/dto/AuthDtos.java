package br.com.taskflow.taskflow_api.dto;

import br.com.taskflow.taskflow_api.model.UserAccount;
import jakarta.validation.constraints.*;

public final class AuthDtos {
    private AuthDtos() {}
    public record RegisterRequest(
        @NotBlank @Size(max=100) String displayName,
        @NotBlank @Email @Size(max=254) String email,
        @NotBlank @Size(min=12,max=72) String password
    ) {}
    public record LoginRequest(
        @NotBlank @Email @Size(max=254) String email,
        @NotBlank @Size(max=72) String password
    ) {}
    public record UserProfile(String id, String displayName, String email) {
        public static UserProfile from(UserAccount account) {
            return new UserProfile(account.getId(), account.getDisplayName(), account.getEmail());
        }
    }
    public record AuthResponse(String accessToken, String tokenType, long expiresIn, UserProfile user) {}
}
