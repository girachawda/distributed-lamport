package digt3203.lamport.configuration;

/**
 * Immutable value object holding the network address of one distributed process.
 */
public class ProcessConfig {

    private final String processId;
    private final String host;
    private final int port;

    public ProcessConfig(String processId, String host, int port) {
        this.processId = processId;
        this.host = host;
        this.port = port;
    }

    public String getProcessId() { return processId; }
    public String getHost()      { return host; }
    public int    getPort()      { return port; }

    @Override
    public String toString() {
        return processId + " " + host + ":" + port;
    }
}
