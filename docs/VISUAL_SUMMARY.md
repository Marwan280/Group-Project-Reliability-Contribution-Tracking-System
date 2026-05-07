# Architecture Summary & Visual Diagrams

## Quick Reference: What Each Document Contains

| Document | Purpose | Read If You Want To... |
|----------|---------|------------------------|
| **README.md** | Project overview | Get started quickly, understand the project |
| **ARCHITECTURE.md** | Complete system design | Understand the full architecture, design decisions, patterns |
| **PROJECT_STRUCTURE.md** | Package organization | Know which class goes where, package responsibilities |
| **PROTOCOL.md** | Communication spec | Understand client-server messages and formats |

---

## System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                        CLIENT APPLICATION                           │
│  ┌────────────────────────────────────────────────────────────────┐ │
│  │ ClientMenu (UI)                                                │ │
│  │ ├─ Display menu options                                        │ │
│  │ ├─ Get user input                                              │ │
│  │ └─ Show results                                                │ │
│  └─────────────────┬──────────────────────────────────────────────┘ │
│                    │                                                 │
│  ┌─────────────────▼──────────────────────────────────────────────┐ │
│  │ ClientController (Coordinator)                                 │ │
│  │ ├─ Communicate with server                                     │ │
│  │ ├─ Parse responses                                             │ │
│  │ └─ Maintain local state (current user, room)                   │ │
│  └─────────────────┬──────────────────────────────────────────────┘ │
│                    │ Socket I/O                                      │
└────────────────────┼──────────────────────────────────────────────────┘
                     │
                TCP │ Socket
                     │
┌────────────────────▼──────────────────────────────────────────────────┐
│                        SERVER APPLICATION                              │
│  ┌──────────────────────────────────────────────────────────────────┐ │
│  │ Server (Entry Point)                                             │ │
│  │ └─ Listens on port 9999                                          │ │
│  │ └─ Accepts client connections in loop                           │ │
│  │ └─ Spawns ClientHandler threads                                 │ │
│  └──────────────────┬───────────────────────────────────────────────┘ │
│                     │                                                  │
│  ┌──────────────────▼───────────────────────────────────────────────┐ │
│  │ Thread Pool (ExecutorService)                                    │ │
│  │ ┌────────┐  ┌────────┐  ┌────────┐  ┌─────────┐                  │ │
│  │ │Handler │  │Handler │  │Handler │  │Handler N│                  │ │
│  │ │Thread 1│  │Thread 2│  │Thread 3│  │(Reserve)│                  │ │
│  │ └────┬───┘  └────┬───┘  └────┬───┘  └─────────┘                  │ │
│  │      │           │           │                                     │ │
│  │      └───────────┼───────────┘                                     │ │
│  │                  │                                                 │
│  │  ┌───────────────▼────────────────────────────────────────────┐  │ │
│  │  │ ServerController (Coordinator & Facade)                   │  │ │
│  │  │ ┌──────────────────────────────────────────────────────┐  │  │ │
│  │  │ │ Service Layer                                        │  │  │ │
│  │  │ ├─ AuthService (login, register)                       │  │  │ │
│  │  │ ├─ TaskService (create, assign, complete)             │  │  │ │
│  │  │ ├─ RoomService (create, join, members)                │  │  │ │
│  │  │ ├─ ActivityTracker (log activities)                   │  │  │ │
│  │  │ └─ ReliabilityCalculator (score calculation)          │  │  │ │
│  │  └──────────────┬───────────────────────────────────────┘  │  │ │
│  │                 │                                            │  │ │
│  │  ┌──────────────▼────────────────────────────────────────┐  │  │ │
│  │  │ Shared Server State (Thread-Safe)                    │  │  │ │
│  │  │ ├─ User Registry: Map<userId, User>                  │  │  │ │
│  │  │ ├─ Room Registry: Map<roomId, ProjectRoom>           │  │  │ │
│  │  │ ├─ Task Repository: Map<taskId, Task>                │  │  │ │
│  │  │ ├─ Activity Buffer: Queue<ActivityLog>               │  │  │ │
│  │  │ └─ Connected Clients: Map<userId, ClientHandler>     │  │  │ │
│  │  └──────────────┬───────────────────────────────────────┘  │  │ │
│  │                 │                                            │  │ │
│  │  ┌──────────────▼────────────────────────────────────────┐  │  │ │
│  │  │ Storage Layer (File Persistence)                      │  │  │ │
│  │  │ ├─ UserFileStorage (users.csv)                        │  │  │ │
│  │  │ ├─ TaskFileStorage (tasks.csv)                        │  │  │ │
│  │  │ ├─ RoomFileStorage (rooms.csv)                        │  │  │ │
│  │  │ └─ LogFileStorage (activity_logs.csv)                 │  │  │ │
│  │  └──────────────┬───────────────────────────────────────┘  │  │ │
│  │                 │                                            │  │ │
│  │                 └────────────────────────────────────────────┘  │ │
│  └──────────────────────────────────────────────────────────────────┘ │
│                             │                                          │
└─────────────────────────────┼──────────────────────────────────────────┘
                              │
                        ┌─────▼─────┐
                        │   data/    │
                        │  (Files)   │
                        └────────────┘
```

---

## Class Hierarchy Diagram

```
Object
├── User (abstract)
│   ├── Member
│   │   Attributes: assignedTasks, completedTasks, loginFrequency
│   │   Methods: assignTask(), completeTask(), getReliabilityScore()
│   │
│   └── Leader
│       Attributes: ownedRooms, createdTasks, managedMembers
│       Methods: createRoom(), createTask(), viewRoomReport()
│
├── Task
│   Attributes: taskId, title, dueDate, assignedTo, status, priority
│   Methods: assignTo(), complete(), updateStatus(), isOverdue()
│
├── ProjectRoom
│   Attributes: roomId, leaderId, members[], tasks[]
│   Methods: addMember(), removeTask(), getMemberCount()
│
├── ActivityLog
│   Attributes: logId, userId, activityType, timestamp, metadata
│   Methods: addMetadata(), isRecentActivity()
│
├── FileManager (abstract)
│   ├── UserFileStorage
│   ├── TaskFileStorage
│   ├── RoomFileStorage
│   └── LogFileStorage
│
└── Services
    ├── AuthService
    ├── TaskService
    ├── RoomService
    ├── ActivityTracker
    └── ReliabilityCalculator
```

---

## Data Flow Diagram: Task Completion

```
┌─────────────┐
│   Member    │
│   (Client)  │
└──────┬──────┘
       │ "COMPLETE_TASK|T001|U001"
       │
       ▼
┌──────────────────────┐
│ ClientHandler Thread │
│ (Server)             │
│ ├─ Read command      │
│ └─ Parse params      │
└──────┬───────────────┘
       │
       ▼
┌──────────────────────────────┐
│ ServerController             │
│ ├─ Get TaskService           │
│ └─ Get ActivityTracker       │
└──────┬───────────────────────┘
       │
       ▼
┌──────────────────────────────┐
│ TaskService.completeTask()   │
│ ├─ Validate task exists      │
│ ├─ Validate assignment       │
│ ├─ Update task status        │
│ ├─ Save to file              │
│ └─ Call ActivityTracker      │
└──────┬───────────────────────┘
       │
       ▼
┌──────────────────────────────┐
│ ActivityTracker              │
│ ├─ Create ActivityLog        │
│ ├─ Add to buffer             │
│ └─ Trigger score recalc      │
└──────┬───────────────────────┘
       │
       ▼
┌──────────────────────────────┐
│ ReliabilityCalculator        │
│ ├─ Get member's stats        │
│ ├─ Calculate new score       │
│ └─ Update cache              │
└──────┬───────────────────────┘
       │
       ▼
┌──────────────────────────────┐
│ Send Response to Client      │
│ "SUCCESS|T001|date|10pts"    │
└──────┬───────────────────────┘
       │
       ▼
┌──────────────────────────────┐
│ Broadcast Notifications      │
│ ├─ To all room members       │
│ ├─ TASK_COMPLETED|T001|U001  │
│ └─ SCORE_UPDATED|U001|85.5   │
└──────────────────────────────┘
```

---

## Threading Model

```
JVM Process (Single Server)
│
├─ Main Server Thread
│  ├─ Runs: while(isRunning) { serverSocket.accept() }
│  ├─ Blocks: Waiting for client connections
│  └─ Creates: ClientHandler instances
│
├─ Activity Flush Thread
│  ├─ Runs: while(isRunning) { sleep(5s); flush() }
│  ├─ Purpose: Batch-write activity logs to disk
│  └─ Daemon: Yes (dies with main)
│
└─ Thread Pool (ExecutorService, size=20)
   ├─ ClientHandler 1
   │  └─ Runs: while(isConnected) { readCommand(); processCommand(); }
   │
   ├─ ClientHandler 2
   │  └─ Runs: while(isConnected) { readCommand(); processCommand(); }
   │
   ├─ ... (up to 20 threads)
   │
   └─ Idle threads waiting for tasks


SHARED DATA (Protected by Synchronization)
├─ userRegistry: synchronized(userLock) { ... }
├─ roomRegistry: synchronized(roomLock) { ... }
├─ taskRepository: synchronized(taskLock) { ... }
├─ activityBuffer: synchronized(bufferLock) { ... }
└─ connectedClients: synchronized(clientLock) { ... }
```

---

## Communication Sequence: Login

```
Client                         Server
  │                              │
  ├──────────────────────────────>│
  │  LOGIN|alice|Password123      │
  │                               │ (ClientHandler thread)
  │                     ┌─────────┘
  │                     │ Parse command
  │                     │
  │                     ├─────────────────┐
  │                     │ AuthService     │
  │                     │ .login()        │
  │                     ├─────────────────┘
  │                     │
  │                     │ Check credentials
  │                     │ Create session
  │                     │
  │<──────────────────────────────┤
  │  SUCCESS|U001|alice|          │
  │  alice@uni.edu|MEMBER|false   │
  │                               │
  │                               │
  │  (Background: Register in     │
  │   connectedClients map)       │
  │                               │
```

---

## Reliability Score Calculation

```
┌─────────────────────────────────────────────────┐
│ ReliabilityCalculator.calculateScore(Member, Room)  │
└──────────────────┬──────────────────────────────┘
                   │
         ┌─────────┴──────────┐
         │                    │
    ┌────▼───────────┐   ┌───▼──────────────┐
    │ Component 1    │   │ Component 2      │
    │ TASK          │   │ LOGIN            │
    │ COMPLETION    │   │ FREQUENCY        │
    │ (Weight: 40%) │   │ (Weight: 25%)    │
    │               │   │                  │
    │ comp/total *  │   │ logins/expected *│
    │ 100 * 0.40    │   │ 100 * 0.25       │
    └────┬──────────┘   └────┬─────────────┘
         │                    │
         │                    │
    ┌────▼───────────┐   ┌───▼──────────────┐
    │ Component 3    │   │ Component 4      │
    │ ACTIVITY       │   │ INACTIVITY       │
    │ CONSISTENCY    │   │ PENALTY          │
    │ (Weight: 20%) │   │ (Weight: 15%)    │
    │               │   │                  │
    │ activeDays/   │   │ -days/14 * 15    │
    │ totalDays *   │   │ (max 15)         │
    │ 100 * 0.20    │   │                  │
    └────┬──────────┘   └────┬─────────────┘
         │                    │
         └─────────┬──────────┘
                   │
         ┌─────────▼──────────┐
         │ Final Score =      │
         │ 50 (base)          │
         │ + Comp1            │
         │ + Comp2            │
         │ + Comp3            │
         │ - Comp4            │
         │ = Score (0-100)    │
         └─────────┬──────────┘
                   │
         ┌─────────▼──────────┐
         │ Determine Level:   │
         │ 90-100: EXCELLENT  │
         │ 70-89:  GOOD       │
         │ 50-69:  AVERAGE    │
         │ 30-49:  POOR       │
         │ 0-29:   UNRELIABLE │
         └────────────────────┘
```

---

## File Persistence Strategy

```
┌─────────────────────────────────────────┐
│ In-Memory State (Thread-Safe)           │
│ ├─ userRegistry (Map)                   │
│ ├─ roomRegistry (Map)                   │
│ ├─ taskRepository (Map)                 │
│ └─ activityBuffer (Queue)               │
└──────────────┬──────────────────────────┘
               │
        ┌──────┴──────────────────┐
        │                         │
    ┌───▼────────┐          ┌────▼──────────┐
    │ Immediate  │          │ Delayed Flush │
    │ Write:     │          │ (Async):       │
    │            │          │                │
    │ Users      │          │ ActivityLogs   │
    │ Rooms      │          │                │
    │ Tasks      │          │ Every 5 secs   │
    │ (on change)│          │ or when full   │
    │            │          │                │
    └───┬────────┘          └────┬──────────┘
        │                         │
        └──────────┬──────────────┘
                   │
         ┌─────────▼─────────┐
         │  CSV Files        │
         ├─ users.csv       │
         ├─ tasks.csv       │
         ├─ rooms.csv       │
         └─ activity_logs.csv
         └───────────────────┘
```

---

## Package Dependency Diagram

```
client/
├─ depends on: models, utils, (Socket API)

server/
├─ depends on: models, services, utils, (Socket API)

services/
├─ depends on: models, storage, interfaces, utils, exceptions

storage/
├─ depends on: models, exceptions, utils

models/
├─ depends on: interfaces, utils

interfaces/
├─ depends on: (nothing - pure contracts)

utils/
├─ depends on: (nothing - pure utilities)

exceptions/
├─ depends on: (nothing - pure exceptions)
```

---

## Implementation Priority

### Phase 1: Foundation (Start Here)
1. Create all enum classes (TaskStatus, Priority, ActivityType)
2. Implement exceptions package
3. Implement models package (User, Member, Leader, Task, ProjectRoom, ActivityLog)
4. Create interfaces package

### Phase 2: Storage & Services
5. Implement storage/FileManager and subclasses
6. Implement services/ (start with AuthService)
7. Implement remaining services

### Phase 3: Server
8. Implement server/Server
9. Implement server/ServerController
10. Implement server/ClientHandler

### Phase 4: Client & Testing
11. Implement client/Client
12. Implement client/ClientController
13. Implement client/ClientMenu
14. Complete testing and debugging

---

## Quick Stats

| Metric | Value |
|--------|-------|
| Total Classes | ~20 |
| Total Interfaces | 3 |
| Total Custom Exceptions | 10+ |
| Enums | 4 |
| CSV Files | 4 |
| Threading Model | Thread Pool (20 threads) |
| Communication Protocol | Text-based (pipe-delimited) |
| Port | 9999 |
| Max Concurrent Clients | 20 |
| Reliability Score Range | 0.0 - 100.0 |
| Scoring Components | 4 (Task, Login, Activity, Inactivity) |

---

## Design Principles Checklist

✅ **Single Responsibility**: Each class has one job  
✅ **Open/Closed**: Classes open for extension (inheritance), closed for modification  
✅ **Liskov Substitution**: Subclasses properly implement parent contracts  
✅ **Interface Segregation**: Interfaces focused on specific contracts  
✅ **Dependency Inversion**: Depend on abstractions, not concrete implementations  
✅ **DRY (Don't Repeat)**: Shared logic in base classes and utilities  
✅ **Separation of Concerns**: Client/Server/Model/Service/Storage layers  
✅ **Thread Safety**: Proper synchronization on shared resources  
✅ **Encapsulation**: Private attributes, public accessors  
✅ **Testability**: Dependency injection, interfaces enable mocking  

---

## Next Steps After Architecture Approval

1. **Create project directory structure** in IDE
2. **Create package directories** under src/
3. **Create interface stubs** for all classes
4. **Implement models first** (immutable, simple)
5. **Implement storage layer** (file I/O)
6. **Implement services** (business logic)
7. **Implement server** (connection handling)
8. **Implement client** (UI and communication)
9. **Write unit tests** for critical components
10. **Integration testing** with multiple clients
11. **Documentation** and code cleanup

---

## Estimated Lines of Code

| Component | Estimated LOC |
|-----------|----------------|
| Models | 800-1000 |
| Interfaces | 50-100 |
| Services | 1200-1500 |
| Storage | 600-800 |
| Server | 400-600 |
| Client | 500-700 |
| Exceptions | 100-150 |
| Utils | 300-400 |
| **Total** | **~4000-5500** |

---

**This architecture document provides a complete roadmap for implementation.**  
**All design decisions are justified and best practices are applied.**  
**Ready for development!**
