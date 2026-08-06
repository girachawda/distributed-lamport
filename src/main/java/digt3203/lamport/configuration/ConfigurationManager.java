package digt3203.lamport.configuration;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Singleton — each JVM process gets its own instance, no cross-process sharing
public class ConfigurationManager {

    private static final int EXPECTED_TOKENS = 3;

    private static volatile ConfigurationManager instance;
    private final Map<String, ProcessConfig> processes = new LinkedHashMap<>();

    private ConfigurationManager() {}

    public static ConfigurationManager getInstance() {
        if (instance == null) {
            synchronized (ConfigurationManager.class) {
                if (instance == null) {
                    instance = new ConfigurationManager();
                }
            }
        }
        return instance;
    }

    // Format: "processId host port" per line; blank lines and # comments are ignored
    public synchronized void load(String filePath) throws IOException {
        processes.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\s+");
                if (parts.length < EXPECTED_TOKENS) continue;
                String id   = parts[0];
                String host = parts[1];
                int    port = Integer.parseInt(parts[2]);
                processes.put(id, new ProcessConfig(id, host, port));
            }
        }
    }

    public ProcessConfig getConfig(String processId) {
        return processes.get(processId);
    }

    public Map<String, ProcessConfig> getAllConfigs() {
        return Collections.unmodifiableMap(processes);
    }

    public List<String> getAllProcessIds() {
        return new ArrayList<>(processes.keySet());
    }

    public List<String> getPeerIds(String ownId) {
        List<String> peers = getAllProcessIds();
        peers.remove(ownId);
        return peers;
    }
}
