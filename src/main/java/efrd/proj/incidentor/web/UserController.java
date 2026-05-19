package efrd.proj.incidentor.web;

import efrd.proj.incidentor.User.*;
import efrd.proj.incidentor.security.AppUserDetailsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@Slf4j
@RequestMapping(value = "/api/user")
public class UserController {
    private final AppUserDetailsService userService;
    public UserController(AppUserDetailsService appUserDetailsService) {
        this.userService = appUserDetailsService;
    }

    @GetMapping
    public ResponseEntity<UserResponse> readUser(String username){
        User user = (User) userService.loadUserByUsername(username);
        UserResponse result = new UserResponse();
        result.setUsername(user.getUsername());
        result.setEmail(user.getEmail());
        result.setRole(user.getRole().toString());
        result.setActive(user.isActive());
        result.setLastTimePassChanged(user.getLastTimePassChanged());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(Authentication authentication){
        String username = authentication.getName();
        User user = (User) userService.loadUserByUsername(username);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        UserResponse result = user.getUserResponse();
        log.info("me");
        return ResponseEntity.ok(result);
    }

    @GetMapping("/emailAndNames")
    public Map<String, String> readAllEmailsAndNames(){
        return userService.getAllUserFullNamesAndMails();
    }


    @PutMapping("/update-pass")
    public boolean updatePassword(@RequestBody UpdatePasswordDto update) {
        return userService.changePassword(
                update.getUsername(),
                update.getOldPassword(),
                update.getNewPassword()
        );

    }

}
