package efrd.proj.incidentor.mitre;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.http.HttpClient;
import java.util.concurrent.*;

@Slf4j
@Service
public class MittreSynchronizerService {
    private final ScheduledExecutorService executor = new ScheduledThreadPoolExecutor(1);
    private final VulnDBParser parser;

    public MittreSynchronizerService(VulnDBParser parser) {
        this.parser = parser;
    }

    @EventListener(ApplicationReadyEvent.class)
    private void syncVulnDB() {
        executor.scheduleWithFixedDelay(new SyncTask(),0,1, TimeUnit.DAYS);
    }

    class SyncTask implements Runnable {

        @Override
        public void run() {
            log.info("Syncing vulnDB...");
            try {
                URL url = new URL("https://raw.githubusercontent.com/mitre/cti/master/enterprise-attack/enterprise-attack.json");
                InputStream stream = url.openStream();
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(stream);
                log.info("root was read");
                    parser.parseAndSave(root.get("objects"));
                log.info("finished");
            }catch(IOException e){
                log.error("error in sync request:", e);
            }
        }
    }
}
