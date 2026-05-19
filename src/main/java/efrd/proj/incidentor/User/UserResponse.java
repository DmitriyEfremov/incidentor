package efrd.proj.incidentor.User;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponse {
    private String fullName;
    private String username;
    private String email;
    private String role;
    private boolean isActive;
    private LocalDateTime lastTimePassChanged;
}
