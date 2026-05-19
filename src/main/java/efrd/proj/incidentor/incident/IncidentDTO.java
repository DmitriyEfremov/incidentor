package efrd.proj.incidentor.incident;

import lombok.Data;

@Data
public class IncidentDTO {
    private String title;
    private String description;
    private String mitreTechId;
    private String emailAssignedTo;
}
