package efrd.proj.incidentor.mitre.data.Tactic;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Tactic {

    @Id
    private String id;

    private String name;
    private String description;
    private String url;
    private String mitreId;
}
