package digt3203.lamport.observer;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class FileLoggerObserver implements EventObserver {

    private final PrintWriter writer;
    private final String      logFileName;

    public FileLoggerObserver(String processId) {
        this.logFileName = processId + ".log";
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new BufferedWriter(new FileWriter(logFileName, false)));
        } catch (IOException e) {
            System.err.println("[FileLoggerObserver] Cannot open " + logFileName + ": " + e.getMessage());
        }
        this.writer = pw;
    }

    @Override
    public synchronized void onEvent(LogEvent event) {
        if (writer == null) return;
        writer.println(ConsoleLoggerObserver.format(event));
        writer.flush();
    }

    public String getLogFileName() { return logFileName; }
}
