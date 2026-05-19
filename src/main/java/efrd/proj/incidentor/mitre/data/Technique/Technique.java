package efrd.proj.incidentor.mitre.data.Technique;

import efrd.proj.incidentor.mitre.data.Mitigation.Mitigation;
import efrd.proj.incidentor.mitre.data.Platform.Platform;
import efrd.proj.incidentor.mitre.data.Software.Software;
import efrd.proj.incidentor.mitre.data.Tactic.Tactic;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "technique")
public class Technique {

    @Id
    private String id;

    @ManyToOne
    @JoinColumn(name="subtechnique_of")
    private Technique subtechniqueOf;

    private String name;
    private String description;
    private String url;
    private String mitreId;

    @Builder.Default
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "technique_mitigation",
            joinColumns = @JoinColumn(name = "technique_id"),
            inverseJoinColumns = @JoinColumn(name="mitigation_id")
    )
    private Set<Mitigation> mitigations = new HashSet<>();

    @Builder.Default
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name="technique_platform",
            joinColumns = @JoinColumn(name = "technique_id"),
            inverseJoinColumns = @JoinColumn(name="platform_id")
    )
    private Set<Platform> platforms = new HashSet<>();

    @Builder.Default
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name="technique_software",
            joinColumns = @JoinColumn(name = "technique_id"),
            inverseJoinColumns = @JoinColumn(name="software_id")
    )
    private Set<Software> software = new HashSet<>();

    @Builder.Default
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "technique_tactic",
            joinColumns = @JoinColumn(name = "technique_id"),
            inverseJoinColumns = @JoinColumn(name="tactic_id")
    )
    private Set<Tactic> tactics = new HashSet<>();
}
