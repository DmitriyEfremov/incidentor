package efrd.proj.incidentor.mitre.data.Software;

import efrd.proj.incidentor.mitre.data.Platform.Platform;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "software")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Software {

    @Id
    private String id;

    private String name;
    private String description;
    private String type;
    private String url;
    private String mitreId;

    @Builder.Default
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "software_platforms",
            joinColumns = @JoinColumn(name = "software_id"),
            inverseJoinColumns = @JoinColumn(name = "platform_id")
    )
    private Set<Platform> platforms= new HashSet<>();

}
