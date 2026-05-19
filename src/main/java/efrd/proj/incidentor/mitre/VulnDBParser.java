package efrd.proj.incidentor.mitre;

import com.google.common.base.Optional;
import efrd.proj.incidentor.mitre.data.Mitigation.Mitigation;
import efrd.proj.incidentor.mitre.data.Mitigation.MitigationRepository;
import efrd.proj.incidentor.mitre.data.Platform.Platform;
import efrd.proj.incidentor.mitre.data.Platform.PlatformRepository;
import efrd.proj.incidentor.mitre.data.Software.Software;
import efrd.proj.incidentor.mitre.data.Software.SoftwareRepository;
import efrd.proj.incidentor.mitre.data.Tactic.Tactic;
import efrd.proj.incidentor.mitre.data.Tactic.TacticRepository;
import efrd.proj.incidentor.mitre.data.Technique.Technique;
import efrd.proj.incidentor.mitre.data.Technique.TechniqueRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import java.util.*;

@Slf4j
@Service
public class  VulnDBParser {
    private final SoftwareRepository softwareRepository;
    private final MitigationRepository mitigationRepository;
    private final TechniqueRepository techniqueRepository;
    private final TacticRepository tacticRepository;
    private final PlatformRepository platformRepository;
    public VulnDBParser(
            SoftwareRepository softwareRepository,
            MitigationRepository mitigationRepository,
            TechniqueRepository techniqueRepository,
            TacticRepository tacticRepository,
            PlatformRepository platformRepository
    ) {
        this.softwareRepository = softwareRepository;
        this.mitigationRepository = mitigationRepository;
        this.techniqueRepository = techniqueRepository;
        this.tacticRepository = tacticRepository;
        this.platformRepository = platformRepository;
    }

    Set<JsonNode> relationships = new HashSet<>();
    Map<String, ArrayList<Platform>> softwarePlatforms = new HashMap<>();
    Set<String> set = new HashSet<>();
    @Transactional
    public void parseAndSave(JsonNode objects) {
        log.info("started vulnDB transaction");
        try{
            objects.forEach(this::saveEntity);
        buildRelationships();
        }
        catch (Exception e){
            log.error("error while transaction, rolling back: ",e);
        }
    }
    protected void saveEntity(JsonNode obj) {
        String id = obj.get("id").asString();
        String name;
        String description =null;
        if(obj.get("description") != null){
            description = obj.get("description").asString();
        }
        JsonNode external=null;
        if(obj.get("external_references") != null){
            external = obj.get("external_references").get(0);
        }

        switch (obj.get("type").asString()){
            case "tool":
            case "malware":
                name = obj.get("name").asString();
                Software software = softwareRepository.findById(id).orElseGet(()->
                        Software.builder().id(id).build()
                );
                software.setName(name);
                software.setDescription(description);
                software.setType(obj.get("labels").get(0).asString());
                software.setUrl(external.get("url").asString());
                software.setMitreId(external.get("external_id").asString());
                softwarePlatforms.put(id,new ArrayList<>());
                JsonNode platforms = obj.get("x_mitre_platforms");
                if (platforms != null) {
                    for (JsonNode platformNode : platforms) {
                        String platformId = platformNode.asString();
                        Platform platform = platformRepository.findById(platformId).orElseGet(
                                () -> platformRepository.save(Platform.builder().id(platformId).build())
                        );
                        softwarePlatforms.get(id).add(platform);
                        software.getPlatforms().add(platform);
                    }
                }
                softwareRepository.save(software);
                break;
            case "course-of-action":
                name = obj.get("name").asString();
                Mitigation mitigation = mitigationRepository.findById(id).orElseGet(()->
                        Mitigation.builder().id(id).build()
                );
                mitigation.setName(name);
                mitigation.setDescription(description);
                mitigation.setUrl(external.get("url").asString());
                mitigation.setMitreId(external.get("external_id").asString());
                mitigationRepository.save(mitigation);
                break;
            case "attack-pattern":
                name = obj.get("name").asString();
                if(obj.get("revoked")!=null && !obj.get("revoked").asBoolean()) {
                    log.info(obj+"");
                    Technique technique = techniqueRepository.findById(id)
                            .orElseGet(() -> Technique.builder().id(id).build()
                            );
                    technique.setName(name);
                    technique.setDescription(description);
                    technique.setUrl(external.get("url").asString());
                    technique.setMitreId(external.get("external_id").asString());
                    technique.setSubtechniqueOf(null);
                    techniqueRepository.save(technique);
                }
                break;
            case"x-mitre-tactic":
                name = obj.get("name").asString();
                Tactic tactic =tacticRepository.findById(id).orElseGet(()->
                        Tactic.builder().id(id).build()
                );
                tactic.setName(name);
                tactic.setDescription(description);
                tactic.setUrl(external.get("url").asString());
                tactic.setMitreId(external.get("external_id").asString());
                tacticRepository.save(tactic);
                break;
            case "relationship":
                relationships.add(obj);
                break;
            default:
                break;
        }
        set.add(obj.get("type").asString());
    }
    protected void buildRelationships(){
        for (JsonNode relationship : relationships) {
            String type = relationship.get("relationship_type").asString();
            String sourceId = relationship.get("source_ref").asString();
            String targetId = relationship.get("target_ref").asString();
            Technique tech;
            if (!targetId.startsWith("attack-pattern")){
            continue;
            }
            tech = techniqueRepository.findById(targetId).get();
            switch (type){
                case "mitigates":
                    Mitigation mit = mitigationRepository.findById(sourceId).get();
                    tech.getMitigations().add(mit);
                    break;
                case "subtechnique-of":

                    Technique child = techniqueRepository.findById(sourceId).get();
                    child.setSubtechniqueOf(tech);
                    break;
                case "uses":
                    if (targetId.startsWith("attack-pattern")&& (sourceId.startsWith("malware") || sourceId.startsWith("tool"))){
                        Software software = softwareRepository.findById(sourceId).get();
                        tech.getSoftware().add(software);
                    }
                    break;
            }
            techniqueRepository.save(tech);

        }

    }

}
