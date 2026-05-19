package efrd.proj.incidentor.incident.incidentLog;

import org.springframework.data.repository.CrudRepository;

public interface IncidentHistoryRepository extends CrudRepository<IncidentLog, Long> {
}
