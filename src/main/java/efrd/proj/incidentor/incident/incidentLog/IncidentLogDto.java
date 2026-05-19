package efrd.proj.incidentor.incident.incidentLog;

import efrd.proj.incidentor.User.User;
import efrd.proj.incidentor.incident.Incident;
import efrd.proj.incidentor.incident.Status;
import lombok.Data;

@Data
public class IncidentLogDto {
    Incident incident;
    String title;
    String description;
    User author;
    User assignedTo;
    Status status;

}
