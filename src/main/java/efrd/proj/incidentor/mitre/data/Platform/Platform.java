package efrd.proj.incidentor.mitre.data.Platform;


import com.fasterxml.jackson.annotation.JsonIgnore;
import efrd.proj.incidentor.mitre.data.Software.Software;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "platform")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Platform {
    @Id
    private String id;

    @Builder.Default
    @ManyToMany(mappedBy = "platforms")
    @JsonIgnore
    private Set<Software> software = new HashSet<>();

}
