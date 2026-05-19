package efrd.proj.incidentor.incident;

import efrd.proj.incidentor.User.User;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface IncidentRepository extends CrudRepository<Incident, UUID> {

    List<Incident> findByAssignedTo(User assignedTo);

}
