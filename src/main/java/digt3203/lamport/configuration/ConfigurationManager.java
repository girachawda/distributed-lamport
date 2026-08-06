package digt3203.lamport.configuration;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Singleton that loads and exposes the shared process configuration file.
 * Each JVM process has its own singleton instance — there is no cross-process sharing.
 * Thread-safe via double-checked locking on getInstance() and synchronized load().
 */
public class ConfigurationManager {

    private static final int EXPECTED_TOKENS = 3;

    private static volatile ConfigurationManager instance;
    private final Map<String, ProcessConfig> processes = new LinkedHashMap<>();

    private ConfigurationManager() {}

    /** Returns the single instance for this JVM process. */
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

    /**
     * Parses the configuration file.
     * Format: one line per process — "processId host port"
     * Blank lines and lines starting with '#' are ignored.
     */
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

    /** Returns the config for a specific process ID, or null if not found. */
    public ProcessConfig getConfig(String processId) {
        return processes.get(processId);
    }

    /** Returns an unmodifiable view of all loaded process configs. */
    public Map<String, ProcessConfig> getAllConfigs() {
        return Collections.unmodifiableMap(processes);
    }

    /** Returns all known process IDs in load order. */
    public List<String> getAllProcessIds() {
        return new ArrayList<>(processes.keySet());
    }

    /**
     * Returns the IDs of every process except the given one.
     * Used by Sender to build the list of valid destinations.
     */
    public List<String> getPeerIds(String ownId) {
        List<String> peers = getAllProcessIds();
        peers.remove(ownId);
        return peers;
    }
}
