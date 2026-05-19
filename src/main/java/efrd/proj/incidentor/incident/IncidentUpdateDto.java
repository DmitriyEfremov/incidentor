package efrd.proj.incidentor.incident;

import lombok.Data;

import java.util.UUID;

@Data
public class IncidentUpdateDto{
    private UUID id;
    private String title;
    private String description;
    private String mitreTechId;
    private Status status;
    private String emailAssignedTo;
    private String resolutionComment;
}
