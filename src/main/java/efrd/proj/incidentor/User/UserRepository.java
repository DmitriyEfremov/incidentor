package efrd.proj.incidentor.User;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Map;

public interface UserRepository extends CrudRepository<User, String> {
    User findByUsername(String username);

    @Query("select u.email, u.fullName from User u where u.role='EXECUTOR'")
    List<String[]> findAllFullNamesAndEmails();

    User findByEmail(String email);
}

