package efrd.proj.incidentor.web;

import efrd.proj.incidentor.User.User;
import efrd.proj.incidentor.User.UserDTO;
import efrd.proj.incidentor.security.AppUserDetailsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/user")
public class AdminUserController {
    private final AppUserDetailsService userService;
    public AdminUserController(AppUserDetailsService appUserDetailsService) {
        this.userService = appUserDetailsService;
    }

    @PostMapping("/create")
    public ResponseEntity<Boolean> createUser(@RequestBody UserDTO userDTO) {
        boolean isSuccessful=userService.createUser(userDTO);
        return ResponseEntity.ok(isSuccessful);
    }

    @PutMapping("/deactivate")
    public ResponseEntity<Boolean> deactivateUser(@RequestBody String username) {
        return ResponseEntity.ok(userService.deactivateUser(username));
    }


}
