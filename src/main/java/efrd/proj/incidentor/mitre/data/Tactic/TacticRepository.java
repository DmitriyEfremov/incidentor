package efrd.proj.incidentor.mitre.data.Tactic;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TacticRepository extends CrudRepository<Tactic, String> {
}
