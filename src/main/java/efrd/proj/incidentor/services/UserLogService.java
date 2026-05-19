package efrd.proj.incidentor.services;

import efrd.proj.incidentor.User.User;
import efrd.proj.incidentor.User.userLog.Action;
import efrd.proj.incidentor.User.userLog.UserLog;
import efrd.proj.incidentor.User.userLog.UserLogRepository;
import efrd.proj.incidentor.security.AppUserDetailsService;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Service;

@Service
public class UserLogService {

    private final UserLogRepository repository;

    public UserLogService(
            UserLogRepository repository
    ) {
        this.repository = repository;
    }

    public void logLogin(Authentication auth, User u) {
        WebAuthenticationDetails details = (WebAuthenticationDetails) auth.getDetails();
        UserLog userLog = UserLog.builder()
                .ipAddress(details.getRemoteAddress())
                .user(u)
                .action(Action.LOGIN)
                .visitedPath("/login")
                .build();
        repository.save(userLog);
    }

    public void logLogout(Authentication auth, User u) {
        WebAuthenticationDetails details = (WebAuthenticationDetails) auth.getDetails();
        UserLog userLog = UserLog.builder()
                .ipAddress(details.getRemoteAddress())
                .user(u)
                .action(Action.LOGOUT)
                .visitedPath("/logout")
                .build();
        repository.save(userLog);
    }

    public void visited(Authentication auth, String path, User u) {
        WebAuthenticationDetails details = (WebAuthenticationDetails) auth.getDetails();
        UserLog userLog = UserLog.builder()
                .ipAddress(details.getRemoteAddress())
                .user(u)
                .action(Action.VISIT_PATH)
                .visitedPath(path)
                .build();
        repository.save(userLog);
    }

}
