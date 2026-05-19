package efrd.proj.incidentor.incident.incidentLog;

import efrd.proj.incidentor.User.User;
import efrd.proj.incidentor.incident.Incident;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "incident_history")
public class IncidentLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @ManyToOne
    @JoinColumn(name = "incident_id")
    private Incident incident;
    @ManyToOne
    @JoinColumn(name = "changed_by")
    private User changedBy;
    private LocalDateTime changedAt;
    private String field;
    private String oldValue;
    private String newValue;

    @PrePersist
    public void prePersist() {
        changedAt = LocalDateTime.now();
    }
}
