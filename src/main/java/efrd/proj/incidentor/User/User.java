package efrd.proj.incidentor.User;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@Table(name = "app_user")
public class User implements UserDetails {

    @Id
    private UUID id;
    private String username;
    private String fullName;
    private String email;
    private String passHash;
@Enumerated(EnumType.STRING)
    private UserRole role;
    private boolean isActive;
    private boolean isBlocked;
    private int failedLoginCount;
    private LocalDateTime lockedUntil;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastTimePassChanged;
    private LocalDateTime lastLogin;
    private int sessionTimeout;

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_"+role.name()));
    }

    @Override
    public String getPassword() {
        return this.passHash;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        if (isBlocked) {
            return lockedUntil != null && lockedUntil.isBefore(LocalDateTime.now());
        }
        return true;
    }
    @Override
    public boolean isEnabled() {
        return isActive;
    }

    @PrePersist
    public void prePersist() {
        updateLastLogin();
        this.createdAt = LocalDateTime.now();
    }
    public void incFailedLoginCount() {
        this.failedLoginCount++;
        if(failedLoginCount%5 == 0){
            this.isBlocked= true;
            this.lockedUntil = LocalDateTime.now().plusMinutes(2);
        }
    }

    public void resetFailedLoginAttempts() {
        this.failedLoginCount = 0;
        this.isBlocked = false;
        this.lockedUntil = null;
    }

    public void updateLastLogin(){
        this.lastLogin = LocalDateTime.now();
    }

    public UserResponse getUserResponse() {
        UserResponse result = new UserResponse();
        result.setFullName(this.fullName);
        result.setUsername(this.getUsername());
        result.setEmail(this.getEmail());
        result.setRole(this.getRole().toString());
        result.setActive(this.isActive());
        result.setLastTimePassChanged(this.getLastTimePassChanged());
        return result;
    }

}
