package efrd.proj.incidentor.security;

import efrd.proj.incidentor.User.User;
import efrd.proj.incidentor.User.UserDTO;
import efrd.proj.incidentor.User.UserRepository;
import efrd.proj.incidentor.User.UserRole;
import efrd.proj.incidentor.services.UserLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AppUserDetailsService implements UserDetailsService {
    private final UserRepository repository;
    private final UserLogService userLogService;

    public AppUserDetailsService(UserRepository repository, UserLogService userLogService) {
        this.repository = repository;
        this.userLogService = userLogService;
    }

    @Transactional(readOnly = true)
    public User findUserByUsername(String username) {
        User user = repository.findByUsername(username);
        if(user == null) {
            log.error("error while loading user='{}'", username);
            throw new UsernameNotFoundException(username);
        }
        return user;
    }
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return findUserByUsername(username);
    }

    @Transactional(readOnly = true)
    public User findUserByEmail(String email) {
        return repository.findByEmail(email);
    }

    @Transactional
    public boolean createUser(UserDTO userDTO) {
        try {
            User user = new User();
            user.setUsername(userDTO.getUsername());
            user.setEmail(userDTO.getEmail());

            user.setRole(UserRole.of(userDTO.getRole()));
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
            user.setPassHash(encoder.encode(userDTO.getPassword()));
            repository.save(user);
            return true;
        }catch (Exception e){
            return false;
        }
    }

    @Transactional
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        User user = findUserByUsername(username);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        if(!user.getPassHash().equals(encoder.encode(oldPassword))) {
            return false;
        }
        user.setPassHash(encoder.encode(newPassword));
        user.setLastTimePassChanged(LocalDateTime.now());
        repository.save(user);
        return true;
    }

    @Transactional
    public void updateLastLoginAndLog(Authentication auth){
        User user = findUserByUsername(auth.getName());
        user.updateLastLogin();
        user.resetFailedLoginAttempts();
        userLogService.logLogin(auth, user);
        repository.save(user);
    }
    @Transactional
    public void failedLogin(String username){
        User user = findUserByUsername(username);
        user.incFailedLoginCount();
        log.info("user='{}' failed to logged in for {} time(s)", username, user.getFailedLoginCount());
        if(user.isBlocked()){
            log.warn("user='{}' is blocked until {}", username, user.getLockedUntil().toString());
        }
        repository.save(user);
    }
    @Transactional
    public boolean deactivateUser(String username){
        User user = findUserByUsername(username);
        user.setActive(false);
        repository.save(user);
        return true;
    }

    @Transactional
    public Map<String, String> getAllUserFullNamesAndMails(){
        Map<String, String> data = new HashMap<>();
        List<String[]> inputFromDB = repository.findAllFullNamesAndEmails();
        for(String [] s:inputFromDB){
            data.put(s[0], s[1]+"("+s[0]+")");
        }
        return data;
    }

    public void logLogout(Authentication auth) {
        userLogService.logLogout(auth, findUserByUsername(auth.getName()));
    }

}
