package efrd.proj.incidentor.web.mitre;

import efrd.proj.incidentor.mitre.data.Technique.Technique;
import efrd.proj.incidentor.mitre.data.Technique.TechniqueRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mitre/technique")
public class TechniqueController {
    private final TechniqueRepository repository;

    public TechniqueController(TechniqueRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/all")
    public Iterable<Technique> findAll() {
        return repository.findAll();
    }

    @GetMapping
    public Map<String,String> getListOfTechniqueNames() {
        Map<String, String> result = new HashMap<>();
        List<String[]> data = repository.getListOfTechniqueNamesWithId();
        for(String[] row : data) {
            result.put(row[0], row[1]);
        }
        return result;
    }

}
