package efrd.proj.incidentor.mitre.data.Mitigation;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MitigationRepository extends CrudRepository<Mitigation, String> {
}
