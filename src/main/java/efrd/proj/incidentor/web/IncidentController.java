package efrd.proj.incidentor.web;

import efrd.proj.incidentor.User.User;
import efrd.proj.incidentor.User.userLog.Action;
import efrd.proj.incidentor.incident.*;
import efrd.proj.incidentor.mitre.data.Technique.Technique;
import efrd.proj.incidentor.mitre.data.Technique.TechniqueRepository;
import efrd.proj.incidentor.security.AppUserDetailsService;
import efrd.proj.incidentor.services.IncidentHistoryService;
import efrd.proj.incidentor.services.UserLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/incident")
public class IncidentController {
    private final IncidentRepository incidentRepository;
    private final TechniqueRepository techniqueRepository;
    private final AppUserDetailsService appUserDetailsService;
    private final IncidentHistoryService incidentHistoryService;
    private final UserLogService userLogService;
    public IncidentController(
            IncidentRepository repository,
            TechniqueRepository techniqueRepository,
            AppUserDetailsService appUserDetailsService,
            IncidentHistoryService incidentHistoryService,
            UserLogService userLogService
    ) {
        incidentRepository = repository;
        this.techniqueRepository = techniqueRepository;
        this.appUserDetailsService = appUserDetailsService;
        this.incidentHistoryService = incidentHistoryService;
        this.userLogService = userLogService;
    }

    @PostMapping("/create")
    public ResponseEntity<Incident> createIncident(@RequestBody IncidentDTO dto, Authentication auth
    ) {
        if(auth==null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        Technique tech = techniqueRepository.findById(dto.getMitreTechId()).orElse(null);
        User user = appUserDetailsService.findUserByUsername(auth.getName());
        User assignee=null;
        if(dto.getEmailAssignedTo() != null) {
            assignee = appUserDetailsService.findUserByEmail(dto.getEmailAssignedTo());
        }
        Incident incident = Incident.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .technique(tech)
                .createdBy(user)
                .status(assignee!=null? Status.IN_PROGRESS:Status.NEW)
                .assignedTo(assignee)
                .build();
        incidentRepository.save(incident);
        incidentHistoryService.logUpdate(incident, null,user, true);
        userLogService.visited(auth,"/incident/create", user);

        return new ResponseEntity<>(incident, HttpStatus.CREATED);
    }
    @GetMapping("/all")
    public ResponseEntity<Iterable<Incident>> readAllIncidents(Authentication auth) {
        if(auth==null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        userLogService.visited(auth,"/incident", appUserDetailsService.findUserByUsername(auth.getName()));

        log.info("Reading all incidents");
        log.info(auth.getAuthorities().toString());
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_EXECUTOR"))) {
            User u =appUserDetailsService.findUserByUsername(auth.getName());
            return ResponseEntity.ok(incidentRepository.findByAssignedTo(u));
        }
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN")) ||
                auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_AUDITOR"))) {}
        return ResponseEntity.ok(incidentRepository.findAll());
    }
    @GetMapping("/{id}")
    public ResponseEntity<Incident> readIncident(Authentication auth, @PathVariable String id) {
        log.info("Reading incident with id {}", id);
        userLogService.visited(auth,"/incident/"+id, appUserDetailsService.findUserByUsername(auth.getName()));

        return ResponseEntity.ok(incidentRepository.findById(UUID.fromString(id)).orElse(null));
    }

    @PutMapping("/update")
    public ResponseEntity<Boolean> updateIncident(@RequestBody IncidentUpdateDto dto, Authentication auth){
        try{
            Incident toUpdate = incidentRepository.findById(dto.getId()).orElse(null);
            Incident old = Incident.builder()
                    .title(toUpdate.getTitle())
                    .description(toUpdate.getDescription())
                    .status(toUpdate.getStatus())
                    .technique(toUpdate.getTechnique())
                    .assignedTo(toUpdate.getAssignedTo())
                    .resolutionComment(toUpdate.getResolutionComment())
                    .createdBy(toUpdate.getCreatedBy())
                    .build();
            User u = null;
            if(toUpdate==null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            toUpdate.setTitle(dto.getTitle());
            toUpdate.setDescription(dto.getDescription());
            toUpdate.setStatus(dto.getStatus());
            toUpdate.setResolutionComment(dto.getResolutionComment());
            if(!auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_EXECUTOR"))){
                u=appUserDetailsService.findUserByEmail(dto.getEmailAssignedTo());
                toUpdate.setAssignedTo(u);
            }

            toUpdate.setTechnique(techniqueRepository.findById(dto.getMitreTechId()).get());
            incidentHistoryService.logUpdate(toUpdate,old, appUserDetailsService.findUserByUsername(auth.getName()), false);
            incidentRepository.save(toUpdate);
            userLogService.visited(auth,"/incident/update", appUserDetailsService.findUserByUsername(auth.getName()));

            return new ResponseEntity<>(true, HttpStatus.OK);
        }
        catch (Exception e) {
            return new ResponseEntity<>(false,HttpStatus.NOT_MODIFIED);
        }
    }

}
