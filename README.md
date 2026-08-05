# Distributed Messaging with Lamport Logical Clocks
### DIGT 3203 – Distributed Systems | Project A

A distributed system simulation of four independent Java processes (P1–P4) that communicate over TCP sockets while maintaining Lamport logical clocks. Each process runs as a separate JVM, uses multiple internal threads, and follows the standard Lamport clock rules for internal, send, and receive events. The system terminates cleanly after each process sends exactly 100 application messages and exchanges TERMINATE signals with all peers.

---

## Quick Start

### 1. Build

```bash
cd distributed-lamport
mvn clean package
```

### 2. Run — open 4 terminals

Each process gets its own terminal. Start them in any order (they retry connections automatically).

```bash
# Terminal 1
./run_P1.sh

# Terminal 2
./run_P2.sh

# Terminal 3
./run_P3.sh

# Terminal 4
./run_P4.sh
```

Or run directly without the scripts:

```bash
java -jar target/lamport.jar P1 config.txt
java -jar target/lamport.jar P2 config.txt
java -jar target/lamport.jar P3 config.txt
java -jar target/lamport.jar P4 config.txt
```

Each process runs until it has sent 100 application messages, exchanged TERMINATE messages with all other processes, and printed its final Lamport clock value. Execution logs are written to `P1.log` – `P4.log` in the current directory.

### 3. Run tests

```bash
mvn test
```

---

## Architecture

| Package | Contents |
|---|---|
| `app` | `ProcessMain` — entry point, parses args |
| `clock` | `LamportClock` — ReentrantLock-protected, all 3 clock rules |
| `communication` | `Message`, `MessageType`, `MessageSerializer` (pipe-delimited TCP) |
| `configuration` | `ConfigurationManager` (Singleton), `ProcessConfig` |
| `factory` | `MessageFactory`, `ProcessFactory` |
| `observer` | `EventManager`, `EventObserver`, `ConsoleLoggerObserver`, `FileLoggerObserver` |
| `process` | `DistributedProcess`, `Sender`, `Receiver`, `MessageProcessor`, `InternalEventGenerator`, `TerminationCoordinator` |
| `strategy` | `DestinationSelectionStrategy`, `RandomDestinationStrategy`, `RoundRobinDestinationStrategy`, `EventScheduleStrategy`, `RandomEventScheduleStrategy` |

### Design patterns used
- **Singleton** — `ConfigurationManager`
- **Factory** — `MessageFactory`, `ProcessFactory`
- **Strategy** — destination selection (random / round-robin) + event scheduling (send vs internal)
- **Observer** — `EventManager` dispatches log events to console and file observers
- **Producer-Consumer** — `Receiver` enqueues raw messages into a `BlockingQueue`; `MessageProcessor` consumes, updates clock, and logs

### Scheduling
- Event delay: 300–1200ms random
- 60% send events, 40% internal events (`RandomEventScheduleStrategy`)
- Destinations chosen uniformly at random from the other 3 processes (`RandomDestinationStrategy`)

---

## Configuration

`config.txt` lists each process ID, host, and port:

```
P1 127.0.0.1 2001
P2 127.0.0.1 2002
P3 127.0.0.1 2003
P4 127.0.0.1 2004
```
