package efrd.proj.incidentor.services;

import efrd.proj.incidentor.User.User;
import efrd.proj.incidentor.incident.Incident;
import efrd.proj.incidentor.incident.IncidentRepository;
import efrd.proj.incidentor.incident.Status;
import efrd.proj.incidentor.incident.incidentLog.IncidentHistoryRepository;
import efrd.proj.incidentor.incident.incidentLog.IncidentLog;
import efrd.proj.incidentor.security.AppUserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class IncidentHistoryService {
    private final IncidentHistoryRepository incidentHistoryRepository;
    private final AppUserDetailsService appUserDetailsService;
    private final IncidentRepository incidentRepository;
    public IncidentHistoryService(
            IncidentHistoryRepository incidentHistoryRepository,
            IncidentRepository incidentRepository,
            AppUserDetailsService appUserDetailsService
    ) {
        this.incidentHistoryRepository = incidentHistoryRepository;
        this.incidentRepository = incidentRepository;
        this.appUserDetailsService = appUserDetailsService;
    }

    public void logUpdate(Incident incident, Incident old,User author, boolean isCreated) {
        if(isCreated || !old.getTitle().equals(incident.getTitle())) {
            IncidentLog log = IncidentLog.builder()
                    .incident(incident)
                    .field("title")
                    .oldValue(isCreated ? "" : incident.getTitle())
                    .newValue(incident.getTitle())
                    .changedBy(author)
                    .build();

            incidentHistoryRepository.save(log);
        }
        if(isCreated || !old.getDescription().equals(incident.getDescription())) {
            IncidentLog log1 = IncidentLog.builder()
                    .incident(incident)
                    .field("description")
                    .oldValue(isCreated ? "" : incident.getDescription())
                    .newValue(incident.getDescription())
                    .changedBy(author)
                    .build();
            incidentHistoryRepository.save(log1);
        }
        if(isCreated || !old.getStatus().equals(incident.getStatus())) {
            IncidentLog log2 = IncidentLog.builder()
                    .incident(incident)
                    .field("status")
                    .oldValue(isCreated ? "" : incident.getStatus().name())
                    .newValue(incident.getStatus().name())
                    .changedBy(author)
                    .build();
            incidentHistoryRepository.save(log2);
        }
        if(isCreated || !old.getTechnique().equals(incident.getTechnique())) {
            IncidentLog log3 = IncidentLog.builder()
                    .incident(incident)
                    .field("mitre_technique_id")
                    .oldValue(isCreated ? "" : incident.getTechnique().getId())
                    .newValue(incident.getTechnique().getId())
                    .changedBy(author)
                    .build();
            incidentHistoryRepository.save(log3);
        }
        if(isCreated || (incident.getAssignedTo()!=null &&old.getAssignedTo()==null)|| !old.getAssignedTo().equals(incident.getAssignedTo())) {
            IncidentLog log4 = IncidentLog.builder()
                    .incident(incident)
                    .changedBy(author)
                    .build();
            log4.setField("assigned_to_id");
            log4.setOldValue(isCreated ||  old.getAssignedTo()==null? "" : incident.getAssignedTo().getId().toString());
            log4.setNewValue(incident.getAssignedTo()==null?"":incident.getAssignedTo().getId().toString());
            incidentHistoryRepository.save(log4);
        }
        if(incident.getStatus()== Status.RESOLVED||incident.getStatus()==Status.REJECTED){
            if(isCreated || (old.getResolutionComment()==null&&incident.getResolutionComment()!=null)||!old.getResolutionComment().equals(incident.getResolutionComment())) {
                IncidentLog log4 = IncidentLog.builder()
                        .incident(incident)
                        .changedBy(author)
                        .build();
                log4.setField("resolution_comment");
                log4.setOldValue(isCreated || old.getResolutionComment()==null? "" : old.getResolutionComment());
                log4.setNewValue(incident.getResolutionComment());
                incidentHistoryRepository.save(log4);
            }
        }
        if(isCreated) {
            IncidentLog log5 = IncidentLog.builder()
                    .incident(incident)
                    .changedBy(author)
                    .build();
            log5.setField("created_by_id");
            log5.setOldValue("");
            log5.setNewValue(incident.getCreatedBy().getId().toString());
            incidentHistoryRepository.save(log5);
        }
    }
}
