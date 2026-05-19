package efrd.proj.incidentor.mitre.data.Mitigation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import efrd.proj.incidentor.mitre.data.Technique.Technique;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "mitigation")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mitigation {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;
    private String description;
    @Column(nullable = false)
    private String url;
    private String mitreId;

    @Builder.Default
    @ManyToMany(mappedBy = "mitigations")
    @JsonIgnore
    private Set<Technique> techniques = new HashSet<>();


}

