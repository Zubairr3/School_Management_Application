package in.brillianceschool.portal.web;

import in.brillianceschool.portal.model.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AccountForm {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 80, message = "Username must be between 3 and 80 characters")
    private String username; 

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
    private String password;

    @NotNull(message = "Role is required")
    private UserRole role = UserRole.STAFF;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getTemporaryPassword() {
        return password;
    }

    public void setTemporaryPassword(String temporaryPassword) {
        this.password = temporaryPassword;
    }

    public UserRole getRole() {
        return role != null ? role.normalize() : UserRole.STAFF;
    }

    public void setRole(UserRole role) {
        this.role = role != null ? role.normalize() : UserRole.STAFF;
    }
}
