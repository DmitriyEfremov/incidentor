package efrd.proj.incidentor.mitre.data.Technique;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TechniqueRepository extends CrudRepository<Technique, String> {
    @Query("select t.id, t.name from Technique t")
    List<String[]> getListOfTechniqueNamesWithId();
}
