package efrd.proj.incidentor.mitre.data.Software;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SoftwareRepository extends CrudRepository<Software, String> {
}
