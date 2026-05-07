# Group Project Reliability & Contribution Tracking System
## Complete Software Architecture Document

**Version:** 1.0  
**Date:** May 7, 2026  
**Status:** Architecture Phase  
**Author:** Senior Java Software Architect  

---

## Table of Contents
1. Executive Summary
2. High-Level System Architecture
3. Project Folder Structure
4. Full Class Design Specification
5. OOP Design & Principles
6. UML Class Diagram
7. Communication Protocol Design
8. Multithreading Architecture
9. File Handling & Storage Design
10. Data Structures
11. Reliability Score System
12. Error Handling Strategy
13. Future Scalability & Enhancements

---

## 1. Executive Summary

The Group Project Reliability & Contribution Tracking System is a **distributed client-server application** designed to monitor and quantify individual contributions in university group projects. The system employs Java socket programming, multi-threaded request handling, and file-based persistence to provide real-time tracking of member activities, task completion, and reliability metrics.

### Core Value Proposition
- **Objective Measurement**: Quantifies contributions through activity logs and task completion
- **Real-time Monitoring**: Server broadcasts activity updates to all connected clients
- **Scalable Architecture**: Supports multiple simultaneous client connections via thread pooling
- **Clean Separation of Concerns**: Modular design with distinct layers for server, client, models, and services

---

## 2. High-Level System Architecture

### 2.1 Overall System Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    NETWORK LAYER                             │
│                  (Java Sockets / TCP)                        │
└────────────┬──────────────────────┬──────────────────────────┘
             │                      │
       ┌─────▼─────┐          ┌─────▼─────┐
       │  CLIENT 1  │          │  CLIENT N  │
       │ (GUI/CLI)  │          │ (GUI/CLI)  │
       │  Instance  │          │  Instance  │
       └─────┬─────┘          └─────┬─────┘
             │                      │
             │    TCP Socket        │
             │    Connection        │
             │                      │
             └──────────┬───────────┘
                        │
                   ┌────▼────────────────────────────────────┐
                   │         SERVER (Multi-threaded)         │
                   │                                          │
                   │  ┌──────────────────────────────────┐   │
                   │  │  Server Socket Listener           │   │
                   │  │  (Accepts incoming connections)   │   │
                   │  └──────────┬───────────────────────┘   │
                   │             │                            │
                   │  ┌──────────▼──────────┐                │
                   │  │ Thread Pool         │                │
                   │  │ ┌────────────────┐  │                │
                   │  │ │ClientHandler 1 │  │                │
                   │  │ ├────────────────┤  │                │
                   │  │ │ClientHandler 2 │  │                │
                   │  │ ├────────────────┤  │                │
                   │  │ │ClientHandler N │  │                │
                   │  │ └────────────────┘  │                │
                   │  └────────┬─────────────┘                │
                   │           │                             │
                   │  ┌────────▼──────────────────────────┐  │
                   │  │  Shared Server State              │  │
                   │  │  ├─ User Registry (sync)          │  │
                   │  │  ├─ Room Management (sync)        │  │
                   │  │  ├─ Task Repository (sync)        │  │
                   │  │  ├─ Activity Logs (sync)          │  │
                   │  │  └─ Reliability Calculations      │  │
                   │  └───────┬──────────────────────────┘   │
                   │          │                              │
                   │  ┌───────▼──────────────────────────┐   │
                   │  │  Service Layer                    │   │
                   │  │  ├─ AuthService                   │   │
                   │  │  ├─ TaskService                   │   │
                   │  │  ├─ RoomService                   │   │
                   │  │  ├─ ActivityTracker               │   │
                   │  │  └─ ReliabilityCalculator         │   │
                   │  └───────┬──────────────────────────┘   │
                   │          │                              │
                   │  ┌───────▼──────────────────────────┐   │
                   │  │  File I/O Layer                  │   │
                   │  │  ├─ UserFileStorage              │   │
                   │  │  ├─ TaskFileStorage              │   │
                   │  │  ├─ RoomFileStorage              │   │
                   │  │  └─ LogFileStorage               │   │
                   │  └──────────────────────────────────┘   │
                   │                                          │
                   └──────────────────────────────────────────┘
                              │
                        ┌─────▼──────┐
                        │  data/      │
                        │  (Persistent Storage)
                        │  - users.csv
                        │  - tasks.csv
                        │  - rooms.csv
                        │  - activity_logs.csv
                        └─────┬──────┘
```

### 2.2 Communication Flow

#### Client-Server Connection Establishment
1. **Client Initialization**: Client socket connects to Server on designated port (e.g., 9999)
2. **Server Acceptance**: ServerSocket accepts connection, creates new Socket
3. **ClientHandler Assignment**: New ClientHandler thread spawned for each client
4. **Handshake**: Client authenticates with server (login/register)
5. **Active Session**: Bidirectional communication established

#### Request-Response Pattern
```
CLIENT                              SERVER
  │                                  │
  ├──── Command Message ────────────>│
  │     (JSON/Text Format)           │
  │                                  │ (Process in ClientHandler)
  │                                  │ (Access shared resources)
  │                                  │ (Update files if needed)
  │<───── Response Message ──────────┤
  │     (Success/Error/Data)         │
  │                                  │
  │                                  │ (Notify other clients if needed)
  │<─── Broadcast Update ─────────────│
  │     (if relevant to client)      │
```

### 2.3 Threading Model

- **Main Server Thread**: Listens for incoming client connections
- **ClientHandler Threads**: Each connected client gets one dedicated thread
  - Runs continuously while client connected
  - Reads incoming messages from client
  - Processes commands via service layer
  - Sends responses back to client
  - Broadcasts notifications to other clients
- **Thread Pool Strategy**: Use `ExecutorService` for efficient thread management
- **Synchronization**: Critical sections (shared resources) use `synchronized` blocks and `ReentrantReadWriteLock`

### 2.4 Socket Communication Flow

```
CLIENT SIDE:
┌─────────────────────────────┐
│ Socket connection            │
│ ├─ InputStream (read)        │
│ └─ OutputStream (write)      │
│ (Buffered readers/writers)   │
└─────────────────────────────┘
         │
    TCP/IP Socket
         │
┌─────────────────────────────┐
│ Server Socket Listener       │
│ Accepts connections          │
│ Creates per-client sockets   │
└─────────────────────────────┘
         │
┌─────────────────────────────┐
│ ClientHandler               │
│ ├─ Socket connection        │
│ ├─ InputStream (read)       │
│ ├─ OutputStream (write)     │
│ └─ Message processing loop  │
└─────────────────────────────┘
```

---

## 3. Project Folder Structure

### 3.1 Recommended Directory Layout

```
GroupProjectReliabilitySystem/
│
├── src/
│   ├── client/
│   │   ├── Client.java                    [Main client entry point]
│   │   ├── ClientController.java          [Orchestrates client logic]
│   │   └── ClientMenu.java                [CLI user interface]
│   │
│   ├── server/
│   │   ├── Server.java                    [Main server entry point]
│   │   ├── ClientHandler.java             [Per-client request handler]
│   │   └── ServerController.java          [Orchestrates server logic]
│   │
│   ├── models/
│   │   ├── User.java                      [Abstract base user class]
│   │   ├── Member.java                    [Regular project member]
│   │   ├── Leader.java                    [Project leader/admin]
│   │   ├── Task.java                      [Task model]
│   │   ├── ProjectRoom.java               [Project group model]
│   │   └── ActivityLog.java               [Activity tracking model]
│   │
│   ├── interfaces/
│   │   ├── Trackable.java                 [Activity tracking contract]
│   │   ├── Reportable.java                [Reporting capabilities]
│   │   └── Authenticatable.java           [Authentication contract]
│   │
│   ├── services/
│   │   ├── AuthService.java               [Authentication/registration]
│   │   ├── TaskService.java               [Task management operations]
│   │   ├── RoomService.java               [Project room operations]
│   │   ├── ActivityTracker.java           [Activity logging service]
│   │   └── ReliabilityCalculator.java     [Scoring algorithm]
│   │
│   ├── storage/
│   │   ├── FileManager.java               [Base file operations]
│   │   ├── UserFileStorage.java           [User persistence]
│   │   ├── TaskFileStorage.java           [Task persistence]
│   │   ├── RoomFileStorage.java           [Room persistence]
│   │   └── LogFileStorage.java            [Activity log persistence]
│   │
│   └── utils/
│       ├── Constants.java                 [System constants]
│       ├── CommandParser.java             [Command parsing logic]
│       ├── InputValidator.java            [Input validation]
│       └── Logger.java                    [Logging utility]
│
├── data/
│   ├── users.csv                          [User data storage]
│   ├── tasks.csv                          [Task data storage]
│   ├── rooms.csv                          [Project room storage]
│   └── activity_logs.csv                  [Activity log storage]
│
├── docs/
│   ├── ARCHITECTURE.md                    [This document]
│   ├── PROTOCOL.md                        [Communication protocol details]
│   └── UML_DIAGRAM.txt                    [Class relationships]
│
├── README.md                              [Project overview & setup]
└── .gitignore                             [Git ignore rules]
```

### 3.2 Package Organization Rationale

| Package | Purpose | Responsibility |
|---------|---------|-----------------|
| **client** | Client application | CLI interface, user interaction, socket communication with server |
| **server** | Server application | Accept connections, coordinate request handling, manage server state |
| **models** | Domain objects | Represent core business entities (User, Task, Room, etc.) |
| **interfaces** | Contracts | Define behaviors that implementations must follow |
| **services** | Business logic | Orchestrate operations across models and storage layers |
| **storage** | Persistence | Read/write data to files, abstract storage implementation |
| **utils** | Common utilities | Constants, helpers, validation, parsing logic |

---

## 4. Full Class Design Specification

### 4.1 Model Layer Classes

#### 4.1.1 User.java (Abstract Base Class)
```
CLASS: User (ABSTRACT)

PURPOSE:
  - Base class for all system users
  - Defines common attributes and behavior
  - Provides foundation for inheritance

ATTRIBUTES:
  - userId: String (unique identifier, primary key)
  - username: String (login name)
  - password: String (hashed)
  - email: String (contact)
  - joinDate: LocalDateTime (account creation)
  - lastLogin: LocalDateTime (last activity)
  - isActive: boolean (account status)

METHODS:
  - User(userId, username, password, email)
  - getUserId(): String
  - getUsername(): String
  - validatePassword(password): boolean
  - setLastLogin(LocalDateTime): void
  - getReliabilityScore(): double (ABSTRACT)
  - getContributionLevel(): String (ABSTRACT)
  - updateProfile(email): void
  - isStillActive(inactiveDays): boolean
  - toString(): String

KEY DESIGN DECISIONS:
  - Abstract class allows user role specialization
  - Each subclass implements reliability calculation differently
  - Password stored (ideally hashed in real implementation)
  - Last login tracks engagement
```

#### 4.1.2 Member.java (Concrete Class)
```
CLASS: Member EXTENDS User

PURPOSE:
  - Represents regular project member
  - Tracks individual contributions
  - Calculates personal reliability score

ATTRIBUTES:
  - assignedTasks: List<Task> (tasks assigned to this member)
  - completedTasks: List<Task> (completed tasks)
  - contributionPoints: int (earned through task completion)
  - loginFrequency: int (number of logins)
  - inactivityDays: int (days since last activity)
  - currentRoom: ProjectRoom (current project)

METHODS:
  - Member(userId, username, password, email)
  - assignTask(Task): void
  - completeTask(Task): void
  - getAssignedTasks(): List<Task>
  - getCompletedTasks(): List<Task>
  - getContributionCount(): int
  - recordLogin(): void
  - @Override getReliabilityScore(): double
  - @Override getContributionLevel(): String
  - getTaskCompletionRate(): double
  - updateInactivityDays(): void

KEY RELATIONSHIPS:
  - Has-Many: assignedTasks, completedTasks
  - Has-One: currentRoom
  - Participates-In: ProjectRoom
```

#### 4.1.3 Leader.java (Concrete Class)
```
CLASS: Leader EXTENDS User

PURPOSE:
  - Represents project room leader/coordinator
  - Can create and assign tasks
  - Manages room members
  - Views analytics and reports

ADDITIONAL ATTRIBUTES:
  - ownedRooms: List<ProjectRoom> (rooms led by this leader)
  - createdTasks: List<Task> (tasks created by leader)
  - managedMembers: List<Member> (members in their rooms)

ADDITIONAL METHODS:
  - Leader(userId, username, password, email)
  - createRoom(roomName, description): ProjectRoom
  - deleteRoom(roomId): void
  - addMemberToRoom(Member, ProjectRoom): void
  - removeMemberFromRoom(Member, ProjectRoom): void
  - createTask(title, description, deadline): Task
  - assignTaskToMember(Task, Member): void
  - viewRoomReport(ProjectRoom): Report
  - getMemberReliabilityReport(Member): Report
  - @Override getReliabilityScore(): double
  - @Override getContributionLevel(): String
  - getRoomCount(): int
  - getMemberCount(): int

KEY RELATIONSHIPS:
  - Owns: ProjectRoom (one-to-many)
  - Creates: Task (one-to-many)
  - Manages: Member (one-to-many)
```

#### 4.1.4 Task.java
```
CLASS: Task

PURPOSE:
  - Represents assignable work units
  - Tracks completion status
  - Associates with assignments and members

ATTRIBUTES:
  - taskId: String (unique identifier)
  - title: String (task name)
  - description: String (detailed description)
  - createdBy: String (creator's userId, likely Leader)
  - createdDate: LocalDateTime
  - dueDate: LocalDateTime (deadline)
  - assignedTo: String (assigned member's userId, nullable)
  - status: TaskStatus (ENUM: PENDING, IN_PROGRESS, COMPLETED, OVERDUE)
  - completionDate: LocalDateTime (when completed, if applicable)
  - estimatedHours: int (effort estimate)
  - priority: Priority (ENUM: LOW, MEDIUM, HIGH, CRITICAL)
  - associatedRoom: String (roomId for context)

METHODS:
  - Task(taskId, title, description, createdBy, dueDate)
  - getTaskId(): String
  - assignTo(memberId): void
  - complete(completionDate): void
  - updateStatus(TaskStatus): void
  - isOverdue(): boolean
  - getTimeToDeadline(): long (in hours)
  - getProgressInfo(): String
  - toString(): String
  - equals(Task): boolean (based on taskId)

KEY DESIGN DECISIONS:
  - Immutable creation details (createdBy, createdDate)
  - Status enum prevents invalid states
  - Priority helps track urgency
  - Nullable assignedTo allows unassigned tasks
```

#### 4.1.5 ProjectRoom.java
```
CLASS: ProjectRoom

PURPOSE:
  - Container for project team and related tasks
  - Manages membership and permissions
  - Tracks room-level statistics

ATTRIBUTES:
  - roomId: String (unique identifier)
  - roomName: String (display name)
  - description: String (room purpose/details)
  - leaderId: String (Leader who created room)
  - createdDate: LocalDateTime
  - members: List<String> (member userIds, using List not Set for ordering)
  - tasks: List<String> (task ids in this room)
  - createdDate: LocalDateTime
  - isActive: boolean (room status)
  - maxMembers: int (capacity, -1 for unlimited)

METHODS:
  - ProjectRoom(roomId, roomName, leaderId, description)
  - getRoomId(): String
  - addMember(memberId): boolean
  - removeMember(memberId): boolean
  - getMemberList(): List<String>
  - isMember(memberId): boolean
  - addTask(taskId): void
  - removeTask(taskId): void
  - getTaskList(): List<String>
  - getTaskCount(): int
  - getMemberCount(): int
  - isLeader(userId): boolean
  - deactivateRoom(): void
  - activateRoom(): void
  - getRoomStatistics(): RoomStatistics
  - toString(): String

KEY DESIGN DECISIONS:
  - Members and tasks stored as IDs for loose coupling
  - Leader identified by ID (not full object) to reduce memory
  - Capacity control supports different team sizes
  - Statistics calculated on-demand
```

#### 4.1.6 ActivityLog.java
```
CLASS: ActivityLog

PURPOSE:
  - Records every significant user action
  - Provides audit trail
  - Enables analytics and scoring

ATTRIBUTES:
  - logId: String (unique identifier)
  - userId: String (who performed action)
  - roomId: String (which room)
  - activityType: ActivityType (ENUM)
    * LOGIN
    * TASK_CREATED
    * TASK_ASSIGNED
    * TASK_COMPLETED
    * LOGOUT
    * PROFILE_UPDATED
    * MESSAGE_SENT
  - activityDescription: String (human-readable)
  - timestamp: LocalDateTime (when occurred)
  - metadata: Map<String, String> (additional context)
    * Example: {taskId: "T001", points: "10"}

METHODS:
  - ActivityLog(logId, userId, roomId, activityType, description)
  - getLogId(): String
  - getUserId(): String
  - getActivityType(): ActivityType
  - getTimestamp(): LocalDateTime
  - addMetadata(key, value): void
  - getMetadata(key): String
  - isRecentActivity(withinHours): boolean
  - toString(): String
  - toCSVFormat(): String (for persistence)

KEY DESIGN DECISIONS:
  - Immutable once created (audit trail requires this)
  - ActivityType enum prevents typos and invalid types
  - Metadata map allows flexible information storage
  - Timestamp enables temporal analysis
```

### 4.2 Interface Layer Classes

#### 4.2.1 Trackable.java (Interface)
```
INTERFACE: Trackable

PURPOSE:
  - Contract for objects that can be tracked
  - Enforces activity logging capability

METHODS:
  - recordActivity(ActivityLog): void
  - getActivityHistory(): List<ActivityLog>
  - getLastActivity(): ActivityLog
  - getActivityCount(): int
  - getActivitySummary(): String

IMPLEMENTING CLASSES:
  - User (and all subclasses)
  - Task
  - ProjectRoom
```

#### 4.2.2 Reportable.java (Interface)
```
INTERFACE: Reportable

PURPOSE:
  - Contract for objects that can generate reports
  - Enforces reporting capability

METHODS:
  - generateReport(): Report
  - getStatistics(): Statistics
  - exportAsCSV(): String
  - exportAsJSON(): String

IMPLEMENTING CLASSES:
  - Member
  - Leader
  - ProjectRoom
```

#### 4.2.3 Authenticatable.java (Interface)
```
INTERFACE: Authenticatable

PURPOSE:
  - Contract for authentication capability
  - Defines login/validation contract

METHODS:
  - authenticate(password): boolean
  - isAuthenticated(): boolean
  - logout(): void
  - hasPermission(action): boolean

IMPLEMENTING CLASSES:
  - User (and all subclasses)
```

### 4.3 Service Layer Classes

#### 4.3.1 AuthService.java
```
CLASS: AuthService

PURPOSE:
  - Handles user registration and login
  - Manages authentication state
  - Validates credentials

ATTRIBUTES:
  - userStorage: UserFileStorage (dependency injection)
  - currentSessions: Map<String, User> (userId -> User object)
  - sessionLock: Object (synchronization)

METHODS:
  - register(username, password, email, role): User
  - login(username, password): User
  - logout(userId): void
  - validateCredentials(username, password): boolean
  - isUsernameAvailable(username): boolean
  - isEmailValid(email): boolean
  - hashPassword(password): String
  - getCurrentSessions(): Map<String, User>
  - isUserOnline(userId): boolean
  - authenticateUser(userId, password): User
  - createLeader(username, password, email): Leader
  - createMember(username, password, email): Member

KEY DESIGN DECISIONS:
  - Separates auth logic from file I/O
  - Maintains in-memory session map
  - Dependency injection for testability
  - Thread-safe with synchronized sections
```

#### 4.3.2 TaskService.java
```
CLASS: TaskService

PURPOSE:
  - Orchestrates all task-related operations
  - Manages task lifecycle
  - Handles assignments

ATTRIBUTES:
  - taskStorage: TaskFileStorage
  - roomService: RoomService
  - activityTracker: ActivityTracker
  - taskLock: Object (synchronization)
  - taskIdCounter: AtomicInteger (thread-safe counter)

METHODS:
  - createTask(title, description, creator, dueDate, room): Task
  - getTask(taskId): Task
  - getAllTasks(): List<Task>
  - getTasksByRoom(roomId): List<Task>
  - getTasksByAssignee(memberId): List<Task>
  - assignTask(taskId, memberId): void
  - updateTaskStatus(taskId, newStatus): void
  - completeTask(taskId): void
  - deleteTask(taskId): void
  - getOverdueTasks(): List<Task>
  - getTaskStatistics(roomId): TaskStatistics
  - recordTaskCompletion(memberId, taskId, points): void
  - generateTaskReport(roomId): Report
  - validateTaskDeadline(dueDate): boolean

KEY DESIGN DECISIONS:
  - Encapsulates task logic from file I/O
  - Integrates with activity tracking
  - AtomicInteger ensures thread-safe ID generation
  - Validation before persistence
```

#### 4.3.3 RoomService.java
```
CLASS: RoomService

PURPOSE:
  - Manages project room lifecycle
  - Handles member management
  - Maintains room statistics

ATTRIBUTES:
  - roomStorage: RoomFileStorage
  - rooms: Map<String, ProjectRoom> (in-memory cache)
  - roomLock: Object (synchronization)
  - roomIdCounter: AtomicInteger

METHODS:
  - createRoom(roomName, description, leaderId): ProjectRoom
  - deleteRoom(roomId): void
  - getRoom(roomId): ProjectRoom
  - getAllRooms(): List<ProjectRoom>
  - getRoomsByLeader(leaderId): List<ProjectRoom>
  - addMemberToRoom(memberId, roomId): void
  - removeMemberFromRoom(memberId, roomId): void
  - getMembers(roomId): List<String>
  - getMemberCount(roomId): int
  - getRoomTasks(roomId): List<String>
  - isRoomFull(roomId): boolean
  - canAddMember(roomId): boolean
  - updateRoomStatus(roomId, isActive): void
  - getRoomStatistics(roomId): RoomStatistics
  - validateRoomSize(roomId, maxMembers): boolean

KEY DESIGN DECISIONS:
  - In-memory cache for performance
  - Synchronization for concurrent access
  - Atomic ID counter prevents duplicates
  - Validates capacity before adding members
```

#### 4.3.4 ActivityTracker.java
```
CLASS: ActivityTracker

PURPOSE:
  - Records all user activities
  - Provides audit trail
  - Enables analytics

ATTRIBUTES:
  - logStorage: LogFileStorage
  - activityBuffer: Queue<ActivityLog> (async buffer)
  - activities: List<ActivityLog> (in-memory history)
  - logLock: Object (synchronization)
  - logIdCounter: AtomicInteger
  - flushThread: Thread (periodic persistence)

METHODS:
  - recordActivity(userId, roomId, activityType, description): void
  - recordActivityWithMetadata(userId, roomId, activityType, description, metadata): void
  - getActivitiesForUser(userId): List<ActivityLog>
  - getActivitiesForRoom(roomId): List<ActivityLog>
  - getRecentActivities(hours): List<ActivityLog>
  - getUserActivityCount(userId, hours): int
  - getActivityStatistics(userId): ActivityStatistics
  - flushActivitiesToDisk(): void
  - clearOldLogs(retentionDays): void
  - generateActivityReport(userId, roomId): Report
  - getLoginFrequency(userId): int
  - getInactivityDays(userId): int

KEY DESIGN DECISIONS:
  - Asynchronous logging with buffer queue
  - Periodic flush to reduce disk I/O
  - Supports metadata for context-rich logging
  - Efficient filtering by user/room/time
```

#### 4.3.5 ReliabilityCalculator.java
```
CLASS: ReliabilityCalculator

PURPOSE:
  - Computes reliability score for members
  - Weights different contribution factors
  - Provides transparent scoring algorithm

ATTRIBUTES:
  - TASK_COMPLETION_WEIGHT: double = 0.40
  - LOGIN_FREQUENCY_WEIGHT: double = 0.25
  - ACTIVITY_CONSISTENCY_WEIGHT: double = 0.20
  - INACTIVITY_PENALTY_WEIGHT: double = 0.15
  - PERFECT_SCORE: double = 100.0
  - MINIMUM_SCORE: double = 0.0

METHODS:
  - calculateReliabilityScore(Member, ProjectRoom): double
  - calculateTaskCompletionScore(Member, ProjectRoom): double
  - calculateLoginFrequencyScore(Member, ProjectRoom): double
  - calculateActivityConsistencyScore(Member, ProjectRoom): double
  - calculateInactivityPenalty(Member): double
  - getReliabilityLevel(score): ReliabilityLevel (ENUM)
    * EXCELLENT (90-100)
    * GOOD (70-89)
    * AVERAGE (50-69)
    * POOR (30-49)
    * UNRELIABLE (0-29)
  - getScoreBreakdown(Member, ProjectRoom): ScoreBreakdown
  - compareMemberReliability(member1, member2, room): int
  - generateScoreReport(Member, ProjectRoom): String
  - getScoreTrends(Member, historyDays): List<Double>

ALGORITHM:
  - Base Score = 50.0
  - Completion Factor = (completedTasks / assignedTasks) * MAX_COMPLETION_SCORE * WEIGHT
  - Login Factor = min(loginCount / expectedLogins, 1.0) * MAX_LOGIN_SCORE * WEIGHT
  - Consistency Factor = (activeDays / periodDays) * MAX_CONSISTENCY_SCORE * WEIGHT
  - Inactivity Penalty = max(inactiveDays / maxAllowedInactiveDays, 1.0) * MAX_PENALTY * WEIGHT
  - Final Score = Base + Completion + Login + Consistency - Inactivity

KEY DESIGN DECISIONS:
  - Stateless service (no mutable state)
  - Configurable weights for fine-tuning
  - Multiple scoring dimensions for fairness
  - Clear penalty system for inactivity
```

### 4.4 Storage Layer Classes

#### 4.4.1 FileManager.java (Abstract Base Class)
```
CLASS: FileManager (ABSTRACT)

PURPOSE:
  - Base class for all file I/O operations
  - Provides common file handling logic
  - Defines persistence contract

ATTRIBUTES:
  - dataDirectory: String (path to data/ folder)
  - charset: Charset (UTF-8)
  - lock: Object (file access synchronization)

METHODS:
  - FileManager(dataDirectory)
  - readFile(filename): List<String>
  - writeFile(filename, lines): void
  - appendFile(filename, line): void
  - fileExists(filename): boolean
  - deleteFile(filename): void
  - createBackup(filename): void
  - parseCSVLine(line): List<String> (ABSTRACT)
  - formatToCSVLine(data): String (ABSTRACT)
  - createFileIfNotExists(filename): void
  - validateDataDirectory(): void

EXCEPTION HANDLING:
  - IOException → wrapped in custom FileStorageException
  - FileNotFoundException → creates file
  - SecurityException → logs and rethrows
```

#### 4.4.2 UserFileStorage.java
```
CLASS: UserFileStorage EXTENDS FileManager

PURPOSE:
  - Persists user data to users.csv
  - Loads users from disk
  - Manages user records

ATTRIBUTES:
  - USERS_FILE: String = "users.csv"
  - userCache: Map<String, User> (in-memory cache)
  - cacheLock: Object

METHODS:
  - loadAllUsers(): List<User>
  - getUserById(userId): User
  - saveUser(user): void
  - updateUser(user): void
  - deleteUser(userId): void
  - getUsersByType(type: Class): List<User>
  - getAllMembers(): List<Member>
  - getAllLeaders(): List<Leader>
  - searchUsersByUsername(pattern): List<User>
  - isUserExists(userId): boolean
  - @Override parseCSVLine(line): User
  - @Override formatToCSVLine(user): String
  - refreshCache(): void
  - backupUserData(): void

CSV FORMAT:
  userId,username,password,email,joinDate,lastLogin,isActive,role

KEY DESIGN DECISIONS:
  - Caching reduces disk I/O
  - Thread-safe cache synchronization
  - Polymorphic deserialization (Member vs Leader)
  - Backup support for data safety
```

#### 4.4.3 TaskFileStorage.java
```
CLASS: TaskFileStorage EXTENDS FileManager

PURPOSE:
  - Persists tasks to tasks.csv
  - Loads tasks from disk
  - Manages task records

ATTRIBUTES:
  - TASKS_FILE: String = "tasks.csv"
  - taskCache: Map<String, Task>
  - cacheLock: Object

METHODS:
  - loadAllTasks(): List<Task>
  - getTaskById(taskId): Task
  - saveTask(task): void
  - updateTask(task): void
  - deleteTask(taskId): void
  - getTasksByRoom(roomId): List<Task>
  - getTasksByAssignee(memberId): List<Task>
  - getTasksByStatus(status): List<Task>
  - getOverdueTasks(): List<Task>
  - @Override parseCSVLine(line): Task
  - @Override formatToCSVLine(task): String
  - refreshCache(): void

CSV FORMAT:
  taskId,title,description,createdBy,createdDate,dueDate,assignedTo,status,completionDate,priority,roomId

KEY DESIGN DECISIONS:
  - Status enum ensures data integrity
  - Nullable assignedTo field for unassigned tasks
  - Caching for frequent queries
```

#### 4.4.4 RoomFileStorage.java
```
CLASS: RoomFileStorage EXTENDS FileManager

PURPOSE:
  - Persists project rooms to rooms.csv
  - Manages room records
  - Handles membership lists

ATTRIBUTES:
  - ROOMS_FILE: String = "rooms.csv"
  - roomCache: Map<String, ProjectRoom>
  - cacheLock: Object

METHODS:
  - loadAllRooms(): List<ProjectRoom>
  - getRoomById(roomId): ProjectRoom
  - saveRoom(room): void
  - updateRoom(room): void
  - deleteRoom(roomId): void
  - getRoomsByLeader(leaderId): List<ProjectRoom>
  - getActiveRooms(): List<ProjectRoom>
  - @Override parseCSVLine(line): ProjectRoom
  - @Override formatToCSVLine(room): String
  - refreshCache(): void

CSV FORMAT:
  roomId,roomName,description,leaderId,createdDate,memberIds,taskIds,isActive,maxMembers
  [memberIds and taskIds are pipe-separated: id1|id2|id3]

KEY DESIGN DECISIONS:
  - Delimited list serialization for nested data
  - Cache reduces parsing overhead
  - Maintains data consistency
```

#### 4.4.5 LogFileStorage.java
```
CLASS: LogFileStorage EXTENDS FileManager

PURPOSE:
  - Persists activity logs to activity_logs.csv
  - Appends logs (never replaces)
  - Efficient query by user/room/time

ATTRIBUTES:
  - LOGS_FILE: String = "activity_logs.csv"
  - logBuffer: Queue<ActivityLog> (batch writing)
  - bufferLock: Object

METHODS:
  - loadAllLogs(): List<ActivityLog>
  - appendLog(log): void
  - appendLogs(logs): void (batch)
  - getLogsByUser(userId): List<ActivityLog>
  - getLogsByRoom(roomId): List<ActivityLog>
  - getLogsByType(activityType): List<ActivityLog>
  - getLogsBetween(startDate, endDate): List<ActivityLog>
  - getRecentLogs(hours): List<ActivityLog>
  - countLogsForUser(userId, hours): int
  - @Override parseCSVLine(line): ActivityLog
  - @Override formatToCSVLine(log): String
  - archiveOldLogs(retentionDays): void
  - flushBuffer(): void

CSV FORMAT:
  logId,userId,roomId,activityType,description,timestamp,metadata
  [metadata is JSON: {"key1":"value1","key2":"value2"}]

KEY DESIGN DECISIONS:
  - Append-only (immutable audit trail)
  - Batch writing for performance
  - JSON metadata for flexibility
  - Archival support for retention
```

### 4.5 Client & Server Classes

#### 4.5.1 Server.java (Main Server Entry Point)
```
CLASS: Server

PURPOSE:
  - Main server application
  - Listens for client connections
  - Delegates to ServerController

ATTRIBUTES:
  - PORT: int = 9999
  - serverSocket: ServerSocket
  - executorService: ExecutorService (thread pool)
  - controller: ServerController
  - isRunning: boolean

METHODS:
  - main(args): void
  - start(): void
  - acceptConnections(): void (runs in loop)
  - stop(): void
  - getPort(): int

RESPONSIBILITIES:
  - Create ServerSocket on port
  - Accept client connections in loop
  - Spawn ClientHandler for each connection
  - Handle graceful shutdown
```

#### 4.5.2 ServerController.java
```
CLASS: ServerController

PURPOSE:
  - Orchestrates server-side operations
  - Manages service instances
  - Coordinates state between services

ATTRIBUTES:
  - authService: AuthService
  - taskService: TaskService
  - roomService: RoomService
  - activityTracker: ActivityTracker
  - reliabilityCalculator: ReliabilityCalculator
  - connectedClients: Map<String, ClientHandler> (userId -> handler)
  - clientLock: Object

METHODS:
  - ServerController()
  - registerClientHandler(userId, handler): void
  - unregisterClientHandler(userId): void
  - getClientHandler(userId): ClientHandler
  - broadcastToRoom(roomId, message): void (notify all in room)
  - broadcastToUser(userId, message): void (direct notification)
  - broadcastToAll(message): void (system message)
  - initializeServices(): void
  - shutdownServices(): void
  - handleClientDisconnect(userId): void
  - getConnectedClientCount(): int
  - getServiceStatistics(): Map<String, ?> (diagnostics)

KEY DESIGN DECISIONS:
  - Maintains registry of connected clients
  - Broadcasts updates to relevant users
  - Centralizes service coordination
  - Supports clean shutdown
```

#### 4.5.3 ClientHandler.java
```
CLASS: ClientHandler IMPLEMENTS Runnable

PURPOSE:
  - Handles single client connection
  - Runs in dedicated thread
  - Processes client commands

ATTRIBUTES:
  - socket: Socket (client connection)
  - controller: ServerController
  - inputReader: BufferedReader (from socket)
  - outputWriter: PrintWriter (to socket)
  - userId: String (authenticated user)
  - isConnected: boolean

METHODS:
  - ClientHandler(socket, controller)
  - @Override run(): void
  - readCommand(): String
  - sendResponse(message): void
  - sendError(errorMessage): void
  - authenticate(): User
  - processCommand(command): void
  - handleLoginCommand(username, password): void
  - handleRegisterCommand(username, password, email, role): void
  - handleCreateRoomCommand(name, description): void
  - handleJoinRoomCommand(roomId): void
  - handleCreateTaskCommand(...): void
  - handleAssignTaskCommand(taskId, memberId): void
  - handleCompleteTaskCommand(taskId): void
  - handleViewReliabilityCommand(memberId, roomId): void
  - disconnect(): void

MESSAGE PROTOCOL:
  REQUEST:  COMMAND|param1|param2|...
  RESPONSE: SUCCESS|data
  RESPONSE: ERROR|error_message

KEY DESIGN DECISIONS:
  - One thread per client ensures isolation
  - BlockingIO until client disconnects
  - Command parser defers to CommandParser utility
  - try-finally ensures cleanup
```

#### 4.5.4 Client.java (Main Client Entry Point)
```
CLASS: Client

PURPOSE:
  - Main client application
  - Connects to server
  - Delegates to ClientController

ATTRIBUTES:
  - SERVER_HOST: String = "localhost"
  - SERVER_PORT: int = 9999
  - socket: Socket
  - controller: ClientController

METHODS:
  - main(args): void
  - connect(): void
  - disconnect(): void
  - isConnected(): boolean
  - getController(): ClientController

RESPONSIBILITIES:
  - Create socket connection to server
  - Initialize ClientController
  - Start CLI menu loop
  - Handle disconnections gracefully
```

#### 4.5.5 ClientController.java
```
CLASS: ClientController

PURPOSE:
  - Manages client-side operations
  - Communicates with server
  - Maintains client state

ATTRIBUTES:
  - socket: Socket
  - inputReader: BufferedReader
  - outputWriter: PrintWriter
  - currentUser: User (logged in user)
  - currentRoom: ProjectRoom (selected room)
  - messageListener: Thread (listens for server messages)

METHODS:
  - ClientController(socket)
  - login(username, password): void
  - register(username, password, email, role): void
  - createRoom(name, description): void
  - joinRoom(roomId): void
  - createTask(title, description, deadline): void
  - assignTask(taskId, memberId): void
  - completeTask(taskId): void
  - getReliabilityScore(memberId, roomId): double
  - getMyTasks(): List<Task>
  - getAvailableRooms(): List<ProjectRoom>
  - getCurrentRoomMembers(): List<Member>
  - getCurrentRoomTasks(): List<Task>
  - sendMessage(message): void
  - receiveMessage(): String
  - startMessageListener(): void
  - stopMessageListener(): void
  - disconnect(): void

KEY DESIGN DECISIONS:
  - Maintains local copy of current user/room
  - Background thread for server updates
  - Synchronized communication
  - Clean API for UI layer
```

#### 4.5.6 ClientMenu.java
```
CLASS: ClientMenu

PURPOSE:
  - CLI user interface
  - Presents options and accepts input
  - Displays results

METHODS:
  - ClientMenu(controller)
  - start(): void (main menu loop)
  - showMainMenu(): int
  - showAuthMenu(): void (login/register)
  - showRoomMenu(): void
  - showTaskMenu(): void
  - showReportMenu(): void
  - displayUser(user): void
  - displayTask(task): void
  - displayRoom(room): void
  - displayReliabilityReport(member, room): void
  - getIntInput(): int
  - getStringInput(): String
  - getYesNoInput(): boolean
  - displayError(message): void
  - displaySuccess(message): void

RESPONSIBILITIES:
  - Present menu options
  - Get user input
  - Display results
  - Delegate actions to controller
```

---

## 5. OOP Design & Principles

### 5.1 Inheritance Hierarchy

```
INHERITANCE TREE:

Object (Java built-in)
│
├── User (ABSTRACT)
│   ├── Member
│   └── Leader
│
├── FileManager (ABSTRACT)
│   ├── UserFileStorage
│   ├── TaskFileStorage
│   ├── RoomFileStorage
│   └── LogFileStorage
│
└── Task
    (no inheritance - final domain object)

OTHER HIERARCHIES:

Enum (Java built-in)
│
├── TaskStatus {PENDING, IN_PROGRESS, COMPLETED, OVERDUE}
├── Priority {LOW, MEDIUM, HIGH, CRITICAL}
├── ActivityType {LOGIN, TASK_CREATED, TASK_COMPLETED, ...}
└── ReliabilityLevel {EXCELLENT, GOOD, AVERAGE, POOR, UNRELIABLE}
```

### 5.2 Abstract Classes

**User.java (Abstract)**
- Cannot be instantiated directly
- Defines common user interface
- Subclasses (Member, Leader) implement role-specific behavior
- Key abstract methods:
  - `getReliabilityScore()`: Different calculation per role
  - `getContributionLevel()`: Role-specific interpretation

**FileManager.java (Abstract)**
- Defines file I/O contract
- Subclasses implement specific CSV parsing/formatting
- Key abstract methods:
  - `parseCSVLine(line)`: Parse role-specific CSV format
  - `formatToCSVLine(data)`: Format role-specific data

### 5.3 Interfaces

**Trackable.java**
- Implemented by: User, Task, ProjectRoom
- Contract: Objects must record and report activities
- Enables polymorphic activity tracking

**Reportable.java**
- Implemented by: Member, Leader, ProjectRoom
- Contract: Objects must generate reports
- Enables polymorphic reporting

**Authenticatable.java**
- Implemented by: User (and subclasses)
- Contract: Objects must support authentication
- Enables polymorphic login validation

### 5.4 Polymorphism Usage

#### 1. Inheritance-based Polymorphism
```java
// In AuthService.register():
User newUser; // Can be Member or Leader based on role
if ("LEADER".equals(role)) {
    newUser = new Leader(...);
} else {
    newUser = new Member(...);
}

// Can call abstract methods polymorphically
double score = newUser.getReliabilityScore();
// Member version calculates task completion
// Leader version calculates room management
```

#### 2. Interface-based Polymorphism
```java
// ActivityTracker works with any Trackable
List<Trackable> trackables = Arrays.asList(member, task, room);
for (Trackable t : trackables) {
    t.recordActivity(log); // Different implementation per type
}
```

#### 3. Service Layer Polymorphism
```java
// FileManager subclasses handle different entity types
FileManager userStorage = new UserFileStorage(dataDir);
FileManager taskStorage = new TaskFileStorage(dataDir);
// Both use parseCSVLine() polymorphically
```

### 5.5 Encapsulation Strategy

#### Access Modifiers
- **private**: Internal implementation details
  - Attributes in all classes
  - Helper methods in services
- **protected**: Inheritance access
  - Base methods in abstract classes
- **public**: External API
  - Main business methods
  - Getters for safe access

#### Example: Task Class Encapsulation
```java
public class Task {
    // private - prevents direct modification
    private String taskId;
    private String title;
    private LocalDateTime createdDate;
    
    // Constructor - controlled initialization
    public Task(String taskId, String title, ...) { ... }
    
    // Getters - read-only access
    public String getTitle() { return title; }
    
    // Controlled mutation methods
    public void assignTo(String memberId) { ... }
    public void complete(LocalDateTime date) { ... }
    
    // Status changes validated internally
    public void updateStatus(TaskStatus status) {
        if (canChangeStatus(status)) {
            this.status = status;
        }
    }
}
```

#### Immutable Fields
Certain fields are intentionally immutable:
- `taskId`, `userId` - primary keys
- `createdDate`, `createdBy` - audit trail
- Prevents accidental modification of identity/history

### 5.6 SOLID Principles Adherence

**Single Responsibility Principle (SRP)**
- AuthService: Only authentication
- TaskService: Only task operations
- FileManager subclasses: Only their specific file type

**Open/Closed Principle (OCP)**
- Abstract classes allow extension without modification
- New user roles can be added by extending User
- New file storage types extend FileManager

**Liskov Substitution Principle (LSP)**
- Member and Leader are substitutable for User
- All subclasses preserve User contract
- FileManager subclasses maintain file I/O contract

**Interface Segregation Principle (ISP)**
- Trackable focuses only on activity tracking
- Reportable focuses only on reporting
- Services aren't forced to implement unused methods

**Dependency Inversion Principle (DIP)**
- Services depend on interfaces (Trackable, Reportable)
- Storage layer abstracts file implementation
- High-level modules don't depend on low-level details

---

## 6. UML Class Diagram

```
╔════════════════════════════════════════════════════════════════════════════════╗
║                         CLASS RELATIONSHIP DIAGRAM                             ║
╚════════════════════════════════════════════════════════════════════════════════╝

┌─────────────────────────┐
│  <<interface>>          │
│  Trackable              │
├─────────────────────────┤
│ + recordActivity()      │
│ + getActivityHistory()  │
└────────────┬────────────┘
             △
             │ implements
             │
    ┌────────┴────────┐
    │                 │
┌───┴──────────┐  ┌──┴─────────────┐
│ User         │  │ ProjectRoom     │
│ <<abstract>> │  ├─────────────────┤
├──────────────┤  │ - roomId        │
│ - userId     │  │ - roomName      │
│ - username   │  │ - leaderId      │
│ - email      │  │ - members[]     │
│ - joinDate   │  │ - tasks[]       │
│ - lastLogin  │  │ - maxMembers    │
├──────────────┤  ├─────────────────┤
│ + authenticate()       │
│ + getReliabilityScore()│  │ + addMember()   │
│ + getContributionLevel()   │ + removeTask()  │
└────┬────────┬──────────┘  │ + getRoomStats()│
     │        │             └─────────────────┘
     │        │
┌────▼──┐  ┌──▼──────┐
│Member │  │ Leader  │
├───────┤  ├─────────┤
│ - ownedRooms[]│
│ - createdTasks[]
│ - managedMembers[]
├───────┤  ├─────────┤
│       │  │         │
└───────┘  └─────────┘


┌──────────────────────────┐
│  Task                    │
├──────────────────────────┤
│ - taskId: String         │
│ - title: String          │
│ - createdBy: String      │
│ - createdDate            │
│ - dueDate                │
│ - assignedTo: String     │
│ - status: TaskStatus     │
│ - priority: Priority     │
│ - associatedRoom: String │
├──────────────────────────┤
│ + assignTo()             │
│ + complete()             │
│ + updateStatus()         │
│ + isOverdue(): boolean   │
└────────┬─────────────────┘
         │ assigned to
         │ 1..*
         │
       Member


┌────────────────────────────┐
│  <<interface>>             │
│  Reportable                │
├────────────────────────────┤
│ + generateReport()         │
│ + getStatistics()          │
│ + exportAsCSV(): String    │
└────────────┬───────────────┘
             △
             │ implements
      ┌──────┼──────────┐
      │      │          │
   Member  Leader   ProjectRoom


┌─────────────────────────────┐
│  ActivityLog                │
├─────────────────────────────┤
│ - logId: String             │
│ - userId: String            │
│ - roomId: String            │
│ - activityType: enum        │
│ - timestamp: LocalDateTime  │
│ - metadata: Map<>           │
├─────────────────────────────┤
│ + getActivityType()         │
│ + isRecentActivity()        │
│ + toCSVFormat(): String     │
└─────────────────────────────┘


┌────────────────────────────────────┐
│  <<abstract>>                      │
│  FileManager                       │
├────────────────────────────────────┤
│ # dataDirectory: String            │
│ # lock: Object                     │
├────────────────────────────────────┤
│ + readFile(): List<String>         │
│ + writeFile(): void                │
│ # parseCSVLine(): T (abstract)     │
│ # formatToCSVLine(): String (abs)  │
└────────────┬───────────────────────┘
             △
             │ extends
    ┌────────┼────────┬────────┬──────────┐
    │        │        │        │          │
┌───┴──┐  ┌──┴───┐ ┌──┴───┐ ┌──┴────┐ ┌──┴─────┐
│User  │  │Task  │ │Room  │ │Log    │ │(others)│
│File  │  │File  │ │File  │ │File   │ │Storage │
│Stor. │  │Stor. │ │Stor. │ │Stor.  │ │        │
└──────┘  └──────┘ └──────┘ └───────┘ └────────┘


┌──────────────────────────────────┐
│  AuthService                     │
├──────────────────────────────────┤
│ - userStorage: FileStorage       │
│ - currentSessions: Map<>         │
├──────────────────────────────────┤
│ + login(): User                  │
│ + register(): User               │
│ + logout(): void                 │
│ + isUserOnline(): boolean        │
└──────────────────────────────────┘


┌──────────────────────────────────┐
│  TaskService                     │
├──────────────────────────────────┤
│ - taskStorage: FileStorage       │
│ - roomService: RoomService       │
│ - activityTracker: ActivityTrack │
├──────────────────────────────────┤
│ + createTask(): Task             │
│ + assignTask(): void             │
│ + completeTask(): void           │
│ + getTasksByRoom(): List<Task>   │
└──────────────────────────────────┘


┌──────────────────────────────────┐
│  RoomService                     │
├──────────────────────────────────┤
│ - roomStorage: FileStorage       │
│ - rooms: Map<>                   │
├──────────────────────────────────┤
│ + createRoom(): ProjectRoom      │
│ + addMemberToRoom(): void        │
│ + removeMemberFromRoom(): void   │
│ + getMembers(): List<>           │
└──────────────────────────────────┘


┌──────────────────────────────────┐
│  ActivityTracker                 │
├──────────────────────────────────┤
│ - logStorage: FileStorage        │
│ - activityBuffer: Queue<>        │
│ - flushThread: Thread            │
├──────────────────────────────────┤
│ + recordActivity(): void         │
│ + getActivitiesForUser(): List   │
│ + getRecentActivities(): List    │
│ + flushActivitiesToDisk(): void  │
└──────────────────────────────────┘


┌──────────────────────────────────┐
│  ReliabilityCalculator           │
├──────────────────────────────────┤
│ - TASK_WEIGHT: double            │
│ - LOGIN_WEIGHT: double           │
│ - ACTIVITY_WEIGHT: double        │
├──────────────────────────────────┤
│ + calculateScore(): double       │
│ + getReliabilityLevel(): enum    │
│ + getScoreBreakdown()            │
└──────────────────────────────────┘


ASSOCIATION TYPES:
─ ─ ─  Dependency (uses)
────  Association (has-a)
─|>─  Inheritance
─△─  Interface Implementation
```

---

## 7. Communication Protocol Design

### 7.1 Message Format

All communication uses **pipe-delimited text protocol** for simplicity:

```
REQUEST_FORMAT:
COMMAND|param1|param2|param3|...

RESPONSE_FORMAT:
SUCCESS|data
ERROR|error_code|error_message
NOTIFICATION|notification_type|data
```

### 7.2 Client Commands & Responses

#### Authentication Commands

**REGISTER Command**
```
REQUEST:  REGISTER|username|password|email|role
          (role: MEMBER or LEADER)

RESPONSE (Success):
SUCCESS|userId|username|email|role

RESPONSE (Error):
ERROR|INVALID_EMAIL|Email format invalid
ERROR|USERNAME_TAKEN|Username already registered
ERROR|WEAK_PASSWORD|Password does not meet requirements
```

**LOGIN Command**
```
REQUEST:  LOGIN|username|password

RESPONSE (Success):
SUCCESS|userId|username|email|role|isLeader

RESPONSE (Error):
ERROR|INVALID_CREDENTIALS|Username or password incorrect
ERROR|ACCOUNT_INACTIVE|Account has been disabled
```

**LOGOUT Command**
```
REQUEST:  LOGOUT|userId

RESPONSE:
SUCCESS|User logged out successfully
```

#### Project Room Commands

**CREATE_ROOM Command**
```
REQUEST:  CREATE_ROOM|leaderId|roomName|description

RESPONSE (Success):
SUCCESS|roomId|roomName|leaderId|createdDate

RESPONSE (Error):
ERROR|INVALID_LEADER|User is not a leader
ERROR|ROOM_EXISTS|Room with this name already exists
```

**JOIN_ROOM Command**
```
REQUEST:  JOIN_ROOM|userId|roomId

RESPONSE (Success):
SUCCESS|roomId|roomName|memberCount|taskCount

RESPONSE (Error):
ERROR|ROOM_FULL|Maximum members reached
ERROR|ROOM_NOT_FOUND|Room does not exist
ERROR|ALREADY_MEMBER|User already in this room
```

**LEAVE_ROOM Command**
```
REQUEST:  LEAVE_ROOM|userId|roomId

RESPONSE:
SUCCESS|User left room
ERROR|NOT_MEMBER|User not in this room
```

**GET_ROOMS Command**
```
REQUEST:  GET_ROOMS|userId

RESPONSE:
SUCCESS|roomId1:roomName1:memberCount1|roomId2:roomName2:memberCount2|...
```

#### Task Commands

**CREATE_TASK Command**
```
REQUEST:  CREATE_TASK|leaderId|roomId|title|description|dueDate|priority
          (dueDate format: YYYY-MM-DD HH:mm)

RESPONSE (Success):
SUCCESS|taskId|title|dueDate|priority

RESPONSE (Error):
ERROR|INVALID_LEADER|Creator not a leader in room
ERROR|INVALID_DATE|Due date is in past
ERROR|ROOM_NOT_FOUND|Room does not exist
```

**ASSIGN_TASK Command**
```
REQUEST:  ASSIGN_TASK|taskId|memberId|leaderId
          (leaderId verifies authority)

RESPONSE (Success):
SUCCESS|taskId|assignedTo|assignmentDate

RESPONSE (Error):
ERROR|TASK_NOT_FOUND|Task does not exist
ERROR|MEMBER_NOT_IN_ROOM|Member not in room
ERROR|NOT_AUTHORIZED|Not leader of this room
ERROR|TASK_ALREADY_ASSIGNED|Task already assigned
```

**COMPLETE_TASK Command**
```
REQUEST:  COMPLETE_TASK|taskId|memberId

RESPONSE (Success):
SUCCESS|taskId|completionDate|pointsEarned

RESPONSE (Error):
ERROR|TASK_NOT_FOUND|Task does not exist
ERROR|NOT_ASSIGNED_TO_USER|Task not assigned to user
ERROR|TASK_ALREADY_COMPLETED|Task already completed
```

**GET_TASKS Command**
```
REQUEST:  GET_TASKS|userId|roomId

RESPONSE:
SUCCESS|taskId1:title1:status1:dueDate1|taskId2:title2:status2:dueDate2|...
```

#### Reporting & Analytics Commands

**GET_RELIABILITY_SCORE Command**
```
REQUEST:  GET_RELIABILITY_SCORE|memberId|roomId

RESPONSE (Success):
SUCCESS|memberId|score|level|details
        (details: completionRate|loginFrequency|consistency|inactivityDays)

RESPONSE (Error):
ERROR|MEMBER_NOT_FOUND|Member does not exist
ERROR|NOT_IN_ROOM|Member not in room
```

**GET_ROOM_REPORT Command**
```
REQUEST:  GET_ROOM_REPORT|roomId|leaderId

RESPONSE (Success):
SUCCESS|roomId|memberCount|taskCount|avgScore|completionRate|report_data

RESPONSE (Error):
ERROR|NOT_AUTHORIZED|Not leader of this room
ERROR|ROOM_NOT_FOUND|Room does not exist
```

**GET_ACTIVITY_LOG Command**
```
REQUEST:  GET_ACTIVITY_LOG|userId|roomId|daysBack

RESPONSE:
SUCCESS|logEntry1:timestamp1:type1|logEntry2:timestamp2:type2|...
```

### 7.3 Notification Broadcasts

Server sends notifications to clients for events they should know about:

**Task Assignment Notification**
```
NOTIFICATION|TASK_ASSIGNED|taskId|title|assignedTo|dueDate
```

**Task Completion Notification**
```
NOTIFICATION|TASK_COMPLETED|taskId|title|completedBy|pointsEarned
```

**Member Joined Room Notification**
```
NOTIFICATION|MEMBER_JOINED|roomId|memberId|username|newMemberCount
```

**Reliability Score Updated Notification**
```
NOTIFICATION|SCORE_UPDATED|memberId|roomId|newScore|previousScore
```

---

## 8. Multithreading Architecture

### 8.1 Thread Model Overview

```
┌─────────────────────────────────────────────────┐
│  SERVER PROCESS (Single JVM)                    │
│                                                 │
│  ┌──────────────────────────────────────────┐  │
│  │ Main Server Thread                       │  │
│  │ ├─ Initializes ServerSocket on port 9999│  │
│  │ ├─ Runs while (isRunning)                │  │
│  │ ├─ Calls serverSocket.accept() (blocking)  │
│  │ │                                        │  │
│  │ └─ When connection received:             │  │
│  │    └─ Create ClientHandler instance      │  │
│  │       └─ Submit to ExecutorService       │  │
│  └────────────────────┬──────────────────────┘  │
│                       │                         │
│  ┌────────────────────▼──────────────────────┐  │
│  │ ExecutorService Thread Pool               │  │
│  │ (Fixed Thread Pool, say 20 threads)      │  │
│  │                                           │  │
│  │  ┌──────────────┐  ┌──────────────┐     │  │
│  │  │ClientHandler1│  │ClientHandler2│ ... │  │
│  │  │  User: Alice │  │ User: Bob    │     │  │
│  │  │  Socket 1    │  │ Socket 2     │     │  │
│  │  │              │  │              │     │  │
│  │  │ while(read){ │  │ while(read){ │     │  │
│  │  │   cmd=readLine()   │   cmd=readLine()    │
│  │  │   processCmd()     │   processCmd()      │
│  │  │   sendResponse()   │   sendResponse()    │
│  │  │ }            │  │ }            │     │  │
│  │  └──────────────┘  └──────────────┘     │  │
│  └───────────────────┬───────────────────────┘  │
│                      │                         │
│  ┌───────────────────▼───────────────────────┐  │
│  │ SHARED SERVER STATE                       │  │
│  │ (Thread-Safe Access Required)             │  │
│  │                                           │  │
│  │  synchronized(userLock) {                 │  │
│  │    - User Registry (HashMap)              │  │
│  │  }                                        │  │
│  │                                           │  │
│  │  synchronized(roomLock) {                 │  │
│  │    - ProjectRoom Map                      │  │
│  │  }                                        │  │
│  │                                           │  │
│  │  synchronized(taskLock) {                 │  │
│  │    - Task Repository                      │  │
│  │  }                                        │  │
│  │                                           │  │
│  │  synchronized(activityLock) {             │  │
│  │    - Activity Log Buffer                  │  │
│  │  }                                        │  │
│  └──────────────────────────────────────────┘  │
│                      │                         │
│  ┌───────────────────▼───────────────────────┐  │
│  │ SERVICE LAYER                             │  │
│  │ (StatelessServices, no local state)       │  │
│  │                                           │  │
│  │  - AuthService                            │  │
│  │  - TaskService                            │  │
│  │  - RoomService                            │  │
│  │  - ActivityTracker                        │  │
│  │  - ReliabilityCalculator                  │  │
│  └───────────────────────────────────────────┘  │
│                      │                         │
│  ┌───────────────────▼───────────────────────┐  │
│  │ FILE I/O LAYER                            │  │
│  │ (Serialized disk access)                  │  │
│  │                                           │  │
│  │  - UserFileStorage   } Protected by       │  │
│  │  - TaskFileStorage   } synchronized()     │  │
│  │  - RoomFileStorage   } blocks             │  │
│  │  - LogFileStorage    }                    │  │
│  └──────────────────────────────────────────┘  │
│                      │                         │
│                      ▼                         │
│              data/ (CSV files)                │
└─────────────────────────────────────────────────┘
```

### 8.2 Thread Roles & Responsibilities

#### Main Server Thread
```java
// Pseudocode
public class Server {
    public void start() {
        ServerSocket serverSocket = new ServerSocket(9999);
        ExecutorService pool = Executors.newFixedThreadPool(20);
        
        while (isRunning) {  // Main thread loop
            Socket clientSocket = serverSocket.accept(); // Blocks
            ClientHandler handler = new ClientHandler(clientSocket);
            pool.execute(handler);  // Submit to thread pool
        }
    }
}
```

#### ClientHandler Threads (One per Client)
```java
public class ClientHandler implements Runnable {
    public void run() {
        try {
            authenticate();  // Login user
            
            while (isConnected) {
                String command = inputReader.readLine();  // Blocks
                processCommand(command);
                sendResponse(result);
            }
        } finally {
            cleanup();
        }
    }
}
```

#### Background Activity Flush Thread
```java
public class ActivityTracker {
    private void startFlushThread() {
        Thread flushThread = new Thread(() -> {
            while (isRunning) {
                try {
                    Thread.sleep(5000);  // Flush every 5 seconds
                    flushActivitiesToDisk();
                } catch (InterruptedException e) {
                    // Handle interrupt
                }
            }
        });
        flushThread.setDaemon(true);
        flushThread.start();
    }
}
```

### 8.3 Synchronization Strategy

#### Critical Sections
Sections where multiple threads access shared data must be synchronized:

```java
// User Registry Access
public class AuthService {
    private Map<String, User> users = new HashMap<>();
    private Object userLock = new Object();
    
    public User login(String username, String password) {
        synchronized (userLock) {  // Only one thread at a time
            User user = users.get(username);
            if (user != null && user.authenticate(password)) {
                return user;
            }
        }
        return null;
    }
}

// Room Membership Update
public class RoomService {
    private Map<String, ProjectRoom> rooms = new HashMap<>();
    private Object roomLock = new Object();
    
    public void addMemberToRoom(String memberId, String roomId) {
        synchronized (roomLock) {
            ProjectRoom room = rooms.get(roomId);
            if (room != null && !room.isMember(memberId)) {
                room.addMember(memberId);
            }
        }
    }
}

// Activity Logging
public class ActivityTracker {
    private Queue<ActivityLog> buffer = new LinkedList<>();
    private Object bufferLock = new Object();
    
    public void recordActivity(ActivityLog log) {
        synchronized (bufferLock) {
            buffer.add(log);  // Thread-safe queue insertion
        }
    }
}
```

#### Alternative: ReentrantReadWriteLock (Advanced)
For high read/low write scenarios:

```java
public class RoomService {
    private Map<String, ProjectRoom> rooms = new HashMap<>();
    private ReadWriteLock roomLock = new ReentrantReadWriteLock();
    
    public ProjectRoom getRoom(String roomId) {
        roomLock.readLock().lock();
        try {
            return rooms.get(roomId);  // Multiple threads can read
        } finally {
            roomLock.readLock().unlock();
        }
    }
    
    public void updateRoom(ProjectRoom room) {
        roomLock.writeLock().lock();
        try {
            rooms.put(room.getRoomId(), room);  // Exclusive write
        } finally {
            roomLock.writeLock().unlock();
        }
    }
}
```

#### Collections for Thread Safety
Use thread-safe collections where appropriate:

```java
// Instead of HashMap (not thread-safe):
Map<String, User> users = new ConcurrentHashMap<>();

// Instead of ArrayList (not thread-safe):
List<ActivityLog> logs = Collections.synchronizedList(new ArrayList<>());

// For blocking queues:
Queue<ActivityLog> buffer = new LinkedBlockingQueue<>();
```

### 8.4 Race Condition Prevention

**Scenario 1: Concurrent Task Completion**
```
PROBLEM:
Thread A: Reads task status = PENDING
Thread B: Reads task status = PENDING
Thread A: Writes task status = COMPLETED
Thread B: Writes task status = IN_PROGRESS  (overwrites A's change!)

SOLUTION: Synchronize entire read-modify-write
synchronized (taskLock) {
    Task task = taskMap.get(taskId);
    if (task.getStatus() == PENDING) {
        task.updateStatus(COMPLETED);  // Atomic
    }
}
```

**Scenario 2: Duplicate User Registration**
```
PROBLEM:
Thread A: Checks if username exists → NO
Thread B: Checks if username exists → NO
Thread A: Creates user with username
Thread B: Creates user with same username (duplicate!)

SOLUTION: Atomic check-and-create
synchronized (userLock) {
    if (!users.containsKey(username)) {
        User newUser = new User(username, ...);
        users.put(username, newUser);
    } else {
        throw new DuplicateUserException();
    }
}
```

### 8.5 Deadlock Prevention

**Strategies:**
1. **Consistent Lock Ordering**: Always acquire locks in same order
   - If accessing both userLock and roomLock, always get userLock first
2. **Lock Timeouts**: Use tryLock with timeout instead of blocking forever
3. **Fine-grained Locking**: Separate locks for different data structures
4. **Avoid Nested Locks**: Don't hold one lock while acquiring another

---

## 9. File Handling & Storage Design

### 9.1 File Structure & Locations

```
data/
├── users.csv              # User accounts and profiles
├── tasks.csv              # Task definitions and status
├── rooms.csv              # Project rooms and membership
└── activity_logs.csv      # Activity log entries
```

### 9.2 Data File Formats

#### users.csv
```
userId|username|password|email|joinDate|lastLogin|isActive|role

Example:
U001|alice_smith|hashedPwd123|alice@university.edu|2026-01-15 09:00:00|2026-05-07 14:30:00|true|MEMBER
U002|bob_johnson|hashedPwd456|bob@university.edu|2026-01-20 10:15:00|2026-05-06 16:45:00|true|MEMBER
L001|prof_williams|hashedPwd789|prof@university.edu|2025-09-01 08:00:00|2026-05-07 08:30:00|true|LEADER
```

**Field Meanings:**
- `userId`: Unique identifier (auto-generated: U001, U002, L001)
- `username`: Login name (unique, required)
- `password`: Hashed password (never plain text)
- `email`: Email address (format validated)
- `joinDate`: Account creation timestamp
- `lastLogin`: Last successful login timestamp
- `isActive`: Account enabled flag
- `role`: MEMBER or LEADER

#### tasks.csv
```
taskId|title|description|createdBy|createdDate|dueDate|assignedTo|status|completionDate|priority|roomId

Example:
T001|Design Database Schema|Create entity-relationship diagram|L001|2026-01-20 10:00|2026-02-03 17:00|U001|COMPLETED|2026-02-02 15:30|HIGH|R001
T002|Implement User Service|Write UserService.java|L001|2026-01-20 10:00|2026-02-10 17:00|U002|IN_PROGRESS|NULL|HIGH|R001
T003|Write Unit Tests|Create JUnit test cases|L001|2026-01-20 10:00|2026-02-15 17:00|NULL|PENDING|NULL|MEDIUM|R001
```

**Field Meanings:**
- `taskId`: Unique task identifier
- `title`: Task name
- `description`: Detailed description
- `createdBy`: Creator's userId (usually leader)
- `createdDate`: When task was created
- `dueDate`: Deadline
- `assignedTo`: Member's userId (NULL if unassigned)
- `status`: PENDING | IN_PROGRESS | COMPLETED | OVERDUE
- `completionDate`: When actually completed (NULL if not done)
- `priority`: LOW | MEDIUM | HIGH | CRITICAL
- `roomId`: Associated project room

#### rooms.csv
```
roomId|roomName|description|leaderId|createdDate|memberIds|taskIds|isActive|maxMembers

Example:
R001|Mobile App Team|Build iOS/Android app|L001|2026-01-15 09:00|U001|U002|U003|T001|T002|T003|T004|true|20
R002|Database Group|Optimize database|L001|2026-02-01 10:00|U004|U005|U006|T005|T006|true|15
```

**Field Meanings:**
- `roomId`: Unique room identifier
- `roomName`: Display name
- `description`: Room purpose/notes
- `leaderId`: Leader's userId
- `createdDate`: Creation date
- `memberIds`: Pipe-separated list of member IDs (U001|U002|U003)
- `taskIds`: Pipe-separated list of task IDs (T001|T002|T003)
- `isActive`: Room enabled flag
- `maxMembers`: Maximum member capacity

#### activity_logs.csv
```
logId|userId|roomId|activityType|description|timestamp|metadata

Example:
L001|U001|R001|LOGIN|User logged in|2026-05-07 09:00:00|{}
L002|U001|R001|TASK_COMPLETED|Completed task T001|2026-05-07 10:30:00|{"taskId":"T001","points":"10"}
L003|U002|R001|LOGIN|User logged in|2026-05-07 09:15:00|{}
L004|U002|R001|TASK_ASSIGNED|Assigned task T002|2026-05-07 11:00:00|{"taskId":"T002","assignedBy":"L001"}
```

**Field Meanings:**
- `logId`: Unique log identifier
- `userId`: User who performed action
- `roomId`: Associated room
- `activityType`: LOGIN | LOGOUT | TASK_CREATED | TASK_ASSIGNED | TASK_COMPLETED | PROFILE_UPDATED | etc.
- `description`: Human-readable description
- `timestamp`: When activity occurred
- `metadata`: JSON object with additional context

### 9.3 Read/Write Strategy

#### Initialization Phase
```java
public void initializeFileSystem() {
    // 1. Check if data directory exists
    File dataDir = new File("data");
    if (!dataDir.exists()) {
        dataDir.mkdir();
    }
    
    // 2. Create CSV files if not exist
    createFileIfNotExists("users.csv");
    createFileIfNotExists("tasks.csv");
    createFileIfNotExists("rooms.csv");
    createFileIfNotExists("activity_logs.csv");
    
    // 3. Load all data into memory
    userStorage.loadAllUsers();
    taskStorage.loadAllTasks();
    roomStorage.loadAllRooms();
    // Don't load all logs (too much memory), load on-demand
}
```

#### Read Strategy
```java
// Lazy Loading with Caching
public class UserFileStorage {
    private Map<String, User> userCache = new HashMap<>();
    private boolean cacheLoaded = false;
    
    public User getUserById(String userId) {
        // Return from cache if loaded
        if (cacheLoaded && userCache.containsKey(userId)) {
            return userCache.get(userId);
        }
        
        // Otherwise load all and return
        if (!cacheLoaded) {
            loadAllUsers();
        }
        return userCache.get(userId);
    }
}

// Activity Logs: Query-based Load (not cached)
public class LogFileStorage {
    public List<ActivityLog> getLogsByUser(String userId) {
        List<ActivityLog> result = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(LOGS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                ActivityLog log = parseCSVLine(line);
                if (log.getUserId().equals(userId)) {
                    result.add(log);
                }
            }
        } catch (IOException e) {
            throw new FileStorageException("Failed to read logs", e);
        }
        
        return result;
    }
}
```

#### Write Strategy
```java
// Immediate Write for Critical Data (Users, Rooms, Tasks)
public class UserFileStorage {
    public void saveUser(User user) {
        synchronized (fileLock) {
            List<String> lines = readFile();
            
            // Find and replace existing user
            boolean found = false;
            for (int i = 0; i < lines.size(); i++) {
                User existing = parseCSVLine(lines.get(i));
                if (existing.getUserId().equals(user.getUserId())) {
                    lines.set(i, formatToCSVLine(user));
                    found = true;
                    break;
                }
            }
            
            // If new user, append
            if (!found) {
                lines.add(formatToCSVLine(user));
            }
            
            writeFile(lines);  // Atomic write
            userCache.put(user.getUserId(), user);
        }
    }
}

// Buffered Write for High-Volume Data (Activity Logs)
public class ActivityTracker {
    private Queue<ActivityLog> buffer = new LinkedQueue<>();
    
    public void recordActivity(ActivityLog log) {
        synchronized (bufferLock) {
            buffer.add(log);  // Quick add to buffer
            
            // Flush periodically (not on every write)
            if (buffer.size() >= BATCH_SIZE) {
                flushActivitiesToDisk();
            }
        }
    }
    
    private void flushActivitiesToDisk() {
        synchronized (bufferLock) {
            List<ActivityLog> batch = new ArrayList<>();
            while (!buffer.isEmpty()) {
                batch.add(buffer.poll());
            }
            logStorage.appendLogs(batch);  // Batch write
        }
    }
}
```

### 9.4 Error Handling

```java
public class FileStorageException extends RuntimeException {
    public FileStorageException(String message) {
        super(message);
    }
    
    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}

// Usage
public void saveUser(User user) {
    try {
        // Read-modify-write logic
    } catch (IOException e) {
        throw new FileStorageException("Failed to save user: " + user.getUserId(), e);
    } catch (SecurityException e) {
        throw new FileStorageException("Permission denied writing to file", e);
    }
}

// Client catches and handles
try {
    authService.register(username, password, email, role);
} catch (FileStorageException e) {
    System.err.println("Cannot save user: " + e.getMessage());
    // Retry or notify user
}
```

### 9.5 Backup & Recovery

```java
public class FileManager {
    public void createBackup(String filename) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String backupName = filename + ".backup." + timestamp;
        
        try {
            Files.copy(
                Paths.get(dataDirectory, filename),
                Paths.get(dataDirectory, backupName)
            );
        } catch (IOException e) {
            logger.warn("Failed to create backup of " + filename, e);
        }
    }
    
    public void restoreFromBackup(String filename, String backupFile) {
        try {
            Files.copy(
                Paths.get(dataDirectory, backupFile),
                Paths.get(dataDirectory, filename),
                StandardCopyOption.REPLACE_EXISTING
            );
        } catch (IOException e) {
            throw new FileStorageException("Failed to restore from backup", e);
        }
    }
}
```

---

## 10. Data Structures

### 10.1 Recommended Data Structures

| Data | Structure | Rationale |
|------|-----------|-----------|
| **Users** | `HashMap<String, User>` (userId → User) | O(1) lookup by userId |
| | `HashMap<String, User>` (username → User) | O(1) lookup by username for login |
| **Tasks** | `HashMap<String, Task>` (taskId → Task) | O(1) lookup |
| | `HashMap<String, List<Task>>` (roomId → tasks) | O(1) get all tasks in room |
| **Project Rooms** | `HashMap<String, ProjectRoom>` (roomId → room) | O(1) lookup |
| | `HashMap<String, List<String>>` (leaderId → roomIds) | O(1) get leader's rooms |
| **Members in Room** | `List<String>` or `Set<String>` | Preserve insertion order or uniqueness |
| **Activity Logs** | `Queue<ActivityLog>` (for buffer) | FIFO processing |
| | `List<ActivityLog>` | Random access for historical queries |
| **Task Assignments** | `HashMap<String, String>` (taskId → assigneeId) | O(1) lookup |
| | `HashMap<String, List<String>>` (userId → taskIds) | O(1) get user's tasks |
| **Reliability Scores** | `HashMap<String, Double>` (userId → score) | O(1) lookup, calculated on-demand |

### 10.2 Collection Usage Patterns

```java
// User Registry
Map<String, User> usersByUserId = new HashMap<>();
Map<String, User> usersByUsername = new HashMap<>();
List<Member> allMembers = new ArrayList<>();
List<Leader> allLeaders = new ArrayList<>();

// Task Management
Map<String, Task> taskById = new HashMap<>();
Map<String, List<Task>> tasksByRoom = new HashMap<>();  // roomId -> [T001, T002, ...]
Map<String, List<Task>> tasksByAssignee = new HashMap<>(); // userId -> [T001, T003, ...]

// Room Management
Map<String, ProjectRoom> roomById = new HashMap<>();
Map<String, List<String>> roomsByLeader = new HashMap<>();  // leaderId -> [R001, R002]
Map<String, Set<String>> membersByRoom = new HashMap<>();   // roomId -> {U001, U002, ...}

// Activity Tracking
Queue<ActivityLog> activityBuffer = new LinkedQueue<>();  // Buffer before flushing
List<ActivityLog> activityHistory = new ArrayList<>();    // Full history

// Scores (cached, recalculated periodically)
Map<String, Map<String, Double>> scoresByMemberAndRoom = new HashMap<>();
// Structure: memberUserId -> (roomId -> reliabilityScore)
```

### 10.3 Time Complexity Analysis

| Operation | Structure | Time | Notes |
|-----------|-----------|------|-------|
| Get user by ID | HashMap | O(1) | Direct lookup |
| Get user by username | HashMap | O(1) | Second index |
| Get all tasks in room | HashMap<roomId, List> | O(1) | Direct list access |
| Find task by ID | HashMap | O(1) | Direct lookup |
| Get user's assigned tasks | HashMap<userId, List> | O(1) | Direct list access |
| Check room membership | Set | O(1) | HashSet contains() |
| Get reliability score | HashMap | O(1) | Cached or calculated |
| Get logs for user | List + filter | O(n) | Sequential search (acceptable for logs) |
| Add member to room | List/Set add() | O(1) | Append operation |
| Remove task | HashMap remove | O(1) | Direct removal |

---

## 11. Reliability Score System

### 11.1 Scoring Algorithm

The reliability score ranges from **0.0 to 100.0** and is calculated as:

```
BASE_SCORE = 50.0

COMPONENT 1: Task Completion (Weight: 40%)
──────────────────────────────────────────
completionRate = completedTasks / assignedTasks
completionScore = completionRate * 100 * 0.40
(If no tasks assigned, score = 0)

COMPONENT 2: Login Frequency (Weight: 25%)
──────────────────────────────────────────
Expected logins per week = 3
loginCount = activity_logins_this_month
expectedLogins = (daysInMonth / 7) * 3
loginRate = min(loginCount / expectedLogins, 1.0)
loginScore = loginRate * 100 * 0.25

COMPONENT 3: Activity Consistency (Weight: 20%)
──────────────────────────────────────────────
activeDays = number of unique days with activity
periodDays = number of days since room joined
consistencyRate = activeDays / periodDays
consistencyScore = consistencyRate * 100 * 0.20

COMPONENT 4: Inactivity Penalty (Weight: 15%)
──────────────────────────────────────────────
daysSinceLastActivity = today - lastActivityDate
MAX_ALLOWED_INACTIVITY = 14 days

if (daysSinceLastActivity > 14) {
    inactivityPenalty = 15.0  // Full penalty
} else {
    inactivityPenalty = (daysSinceLastActivity / 14) * 15.0
}

FINAL SCORE
───────────
finalScore = BASE + completionScore + loginScore + 
             consistencyScore - inactivityPenalty
finalScore = Math.max(0.0, Math.min(100.0, finalScore))  // Clamp 0-100
```

### 11.2 Score Interpretation

```
SCORE RANGE    LEVEL        INTERPRETATION
──────────────────────────────────────────
90 - 100       EXCELLENT    Outstanding contributor, very reliable
70 - 89        GOOD         Consistent contributor, reliable
50 - 69        AVERAGE      Adequate participation, meets expectations
30 - 49        POOR         Below average contribution, needs improvement
0 - 29         UNRELIABLE   Minimal contribution, very unreliable

GRADE ASSIGNMENT:
EXCELLENT  → A (90-100%)
GOOD       → B (70-89%)
AVERAGE    → C (50-69%)
POOR       → D (30-49%)
UNRELIABLE → F (0-29%)
```

### 11.3 Score Components Example

**Member: Alice in Project R001**
- Assigned Tasks: 5
- Completed Tasks: 4
- Completion Rate: 80% → Score: 0.80 * 100 * 0.40 = **32 points**

- Logins in May: 18 (Expected: 12) → Rate: min(18/12, 1.0) = 1.0 → Score: 1.0 * 100 * 0.25 = **25 points**

- Room Joined: May 1 (31 days)
- Active Days: 25 (worked 25 of 31 days) → Rate: 25/31 = 0.806
- Consistency Score: 0.806 * 100 * 0.20 = **16.1 points**

- Last Activity: May 6 (1 day ago) → Penalty: (1/14) * 15 = **1.1 points**

**Final Score: 50 + 32 + 25 + 16.1 - 1.1 = 122.0 → Clamped to 100.0 = EXCELLENT**

### 11.4 Score Recalculation Strategy

```java
public class ReliabilityCalculator {
    // Recalculate scores periodically
    public void updateScoresForRoom(ProjectRoom room) {
        List<String> members = room.getMemberList();
        for (String memberId : members) {
            Member member = userService.getMember(memberId);
            double score = calculateReliabilityScore(member, room);
            scoreCache.put(createKey(memberId, room.getRoomId()), score);
        }
    }
    
    // Trigger recalculation when:
    // 1. Task completed
    // 2. Member logs in/out
    // 3. Periodic job (e.g., every 24 hours)
    // 4. Manual request from leader
}
```

---

## 12. Error Handling Strategy

### 12.1 Custom Exception Hierarchy

```java
// Base Exception
public class ApplicationException extends Exception {
    public ApplicationException(String message) {
        super(message);
    }
    
    public ApplicationException(String message, Throwable cause) {
        super(message, cause);
    }
}

// Domain Exceptions
public class UserException extends ApplicationException { }
public class DuplicateUserException extends UserException { }
public class UserNotFoundException extends UserException { }
public class InvalidCredentialsException extends UserException { }

public class TaskException extends ApplicationException { }
public class TaskNotFoundException extends TaskException { }
public class InvalidTaskStatusException extends TaskException { }

public class RoomException extends ApplicationException { }
public class RoomNotFoundException extends RoomException { }
public class RoomFullException extends RoomException { }

public class AuthenticationException extends ApplicationException { }
public class AuthorizationException extends ApplicationException { }

// Storage Exceptions
public class FileStorageException extends ApplicationException { }
public class DataCorruptionException extends FileStorageException { }
```

### 12.2 Connection Error Handling

```java
public class ClientHandler implements Runnable {
    public void run() {
        try {
            authenticate();
            
            while (isConnected) {
                try {
                    String command = inputReader.readLine();
                    if (command == null) {
                        // Socket closed by client
                        break;
                    }
                    processCommand(command);
                } catch (SocketTimeoutException e) {
                    sendError("Connection timeout, logging out");
                    break;
                } catch (IOException e) {
                    logger.error("Socket I/O error: " + e.getMessage());
                    break;
                }
            }
        } catch (AuthenticationException e) {
            sendError("Authentication failed: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error in ClientHandler: " + e.getMessage(), e);
            sendError("Internal server error");
        } finally {
            disconnect();
        }
    }
    
    private void disconnect() {
        try {
            if (userId != null) {
                controller.unregisterClientHandler(userId);
            }
            socket.close();
        } catch (IOException e) {
            logger.error("Error closing socket: " + e.getMessage());
        }
    }
}
```

### 12.3 Validation Error Handling

```java
// Input Validation Service
public class InputValidator {
    public void validateEmail(String email) throws InvalidInputException {
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new InvalidInputException("Invalid email format");
        }
    }
    
    public void validateUsername(String username) throws InvalidInputException {
        if (username == null || username.length() < 3) {
            throw new InvalidInputException("Username must be at least 3 characters");
        }
        if (!username.matches("^[A-Za-z0-9_]+$")) {
            throw new InvalidInputException("Username can only contain letters, numbers, underscore");
        }
    }
    
    public void validatePassword(String password) throws InvalidInputException {
        if (password == null || password.length() < 6) {
            throw new InvalidInputException("Password must be at least 6 characters");
        }
    }
}

// Usage
public class AuthService {
    public User register(String username, String password, String email, String role) 
        throws InvalidInputException, DuplicateUserException {
        
        validator.validateUsername(username);
        validator.validatePassword(password);
        validator.validateEmail(email);
        
        synchronized (userLock) {
            if (users.containsKey(username)) {
                throw new DuplicateUserException("Username already exists");
            }
            // ... create user
        }
    }
}
```

### 12.4 File Handling Errors

```java
public class FileManager {
    protected List<String> readFile(String filename) throws FileStorageException {
        try {
            Path filePath = Paths.get(dataDirectory, filename);
            return Files.readAllLines(filePath, StandardCharsets.UTF_8);
        } catch (FileNotFoundException e) {
            throw new FileStorageException("File not found: " + filename, e);
        } catch (IOException e) {
            throw new FileStorageException("Failed to read file: " + filename, e);
        } catch (SecurityException e) {
            throw new FileStorageException("Permission denied reading file: " + filename, e);
        }
    }
    
    protected void writeFile(String filename, List<String> lines) throws FileStorageException {
        try {
            // Create backup before writing
            createBackup(filename);
            
            Path filePath = Paths.get(dataDirectory, filename);
            Files.write(filePath, lines, StandardCharsets.UTF_8, 
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new FileStorageException("Failed to write file: " + filename, e);
        } catch (SecurityException e) {
            throw new FileStorageException("Permission denied writing file: " + filename, e);
        }
    }
}
```

### 12.5 Duplicate User Prevention

```java
public class AuthService {
    public User register(String username, String password, String email, String role) {
        synchronized (userLock) {
            // Check username
            if (users.containsKey(username)) {
                throw new DuplicateUserException("Username '" + username + "' already registered");
            }
            
            // Check email
            for (User existingUser : users.values()) {
                if (existingUser.getEmail().equalsIgnoreCase(email)) {
                    throw new DuplicateUserException("Email '" + email + "' already registered");
                }
            }
            
            // Create unique userId
            String userId = generateUniqueUserId(role);
            
            // Create user object
            User newUser = ("LEADER".equals(role)) 
                ? new Leader(userId, username, password, email)
                : new Member(userId, username, password, email);
            
            // Store
            users.put(username, newUser);
            userStorage.saveUser(newUser);
            
            return newUser;
        }
    }
    
    private String generateUniqueUserId(String role) {
        String prefix = "LEADER".equals(role) ? "L" : "U";
        int counter = 1;
        String userId;
        do {
            userId = prefix + String.format("%03d", counter);
            counter++;
        } while (users.values().stream()
                 .anyMatch(u -> u.getUserId().equals(userId)));
        return userId;
    }
}
```

### 12.6 Invalid Task Operations

```java
public class TaskService {
    public void completeTask(String taskId, String memberId) 
        throws TaskException {
        
        synchronized (taskLock) {
            Task task = taskMap.get(taskId);
            if (task == null) {
                throw new TaskNotFoundException("Task not found: " + taskId);
            }
            
            if (!taskId.equals(task.getAssignedTo())) {
                throw new TaskException("Task not assigned to member: " + memberId);
            }
            
            if (task.getStatus() == TaskStatus.COMPLETED) {
                throw new InvalidTaskStatusException("Task already completed");
            }
            
            if (task.getStatus() == TaskStatus.OVERDUE) {
                logger.warn("Completing overdue task: " + taskId);
            }
            
            // Complete task
            task.complete(LocalDateTime.now());
            taskStorage.updateTask(task);
            
            // Record activity
            activityTracker.recordActivity(memberId, task.getAssociatedRoom(),
                ActivityType.TASK_COMPLETED, "Completed task: " + task.getTitle());
            
            // Notify other clients
            controller.broadcastToRoom(task.getAssociatedRoom(),
                "NOTIFICATION|TASK_COMPLETED|" + taskId);
        }
    }
}
```

---

## 13. Future Scalability & Enhancements

### 13.1 Evolution Path

#### Phase 1 (Current): CLI + File Storage
- Command-line interface
- File-based persistence (CSV)
- Single-server deployment
- Java socket programming

#### Phase 2: GUI + Relational Database
```
CHANGES:
- Add Swing/JavaFX GUI for client
- Replace CSV with SQL database (PostgreSQL/MySQL)
- Use JDBC or JPA/Hibernate ORM
- Multi-server support with load balancer
```

**Architecture Changes:**
```java
// Current: File-based
public class UserFileStorage extends FileManager { }

// Future: Database-based
public class UserDatabaseStorage implements IUserStorage {
    private DataSource dataSource;  // Connection pool
    
    public User getUserById(String userId) {
        // SQL query via JDBC/JPA
    }
}

// Interface abstraction (already in place!)
public interface IUserStorage {
    User getUserById(String userId);
    List<User> getAllUsers();
    void saveUser(User user);
}
```

#### Phase 3: REST API + Web App
```
CLIENT                 SERVER
┌──────────┐         ┌────────────┐
│ Web UI   │◄──HTTP──►│ REST API   │
│(React)   │(JSON)    │(Spring)    │
└──────────┘         └────────────┘
                            │
                     ┌──────▼──────┐
                     │  Database   │
                     │(PostgreSQL) │
                     └─────────────┘
```

**Required Changes:**
- Replace socket communication with HTTP
- Add Spring Framework for REST endpoints
- Implement OAuth2 for authentication
- Add database migrations (Liquibase/Flyway)

#### Phase 4: Microservices Architecture
```
API GATEWAY
    │
    ├─► AUTH SERVICE
    │   ├─► Auth Database
    │
    ├─► TASK SERVICE
    │   ├─► Task Database
    │
    ├─► ROOM SERVICE
    │   ├─► Room Database
    │
    └─► ANALYTICS SERVICE
        ├─► Analytics Database
        └─► Message Queue (Kafka)
```

#### Phase 5: Mobile App
- Native Android/iOS using same REST API
- Offline-first caching
- Push notifications

#### Phase 6: AI & Advanced Analytics
- Machine learning for reliability prediction
- Anomaly detection (unusual activity patterns)
- Collaborative filtering for team composition
- Trend analysis and forecasting

### 13.2 Database Migration Path

```java
// Current: FileManager abstraction
public abstract class FileManager {
    protected List<String> readFile(String filename) { ... }
    protected void writeFile(String filename, List<String> lines) { ... }
}

// Future: Storage interface
public interface IUserRepository {
    User getUserById(String userId);
    User getUserByUsername(String username);
    List<User> getAllUsers();
    void saveUser(User user);
    void updateUser(User user);
    void deleteUser(String userId);
}

// Implementations:
public class UserFileStorage implements IUserRepository { }  // Phase 1
public class UserDatabaseStorage implements IUserRepository { } // Phase 2+

// Service layer (no changes needed!)
public class AuthService {
    private IUserRepository userRepository;  // Abstraction
    
    public AuthService(IUserRepository repo) {
        this.userRepository = repo;
    }
}

// Dependency injection wires implementation
// AuthService works with both file AND database!
```

### 13.3 GUI Enhancement

```java
// Phase 1: Console-based
public class ClientMenu {
    public void showMainMenu() {
        System.out.println("=== Main Menu ===");
        System.out.println("1. Create Room");
        System.out.println("2. View Tasks");
        // ...
    }
}

// Phase 2: GUI-based (Swing)
public class ClientGUI extends JFrame {
    private JPanel mainPanel;
    private JButton createRoomButton;
    private JTable tasksTable;
    
    public ClientGUI(ClientController controller) {
        setTitle("Reliability Tracking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Create components
        createRoomButton.addActionListener(e -> onCreateRoom());
        
        add(mainPanel);
        setVisible(true);
    }
    
    private void onCreateRoom() {
        String name = JOptionPane.showInputDialog("Room Name:");
        controller.createRoom(name, "");
    }
}
```

### 13.4 Advanced Features

**1. Real-time Notifications**
```java
// Current: Polling/response messages
// Future: WebSocket for real-time updates
public class NotificationManager {
    private WebSocketServer wsServer;
    
    public void broadcastTaskUpdate(Task task) {
        wsServer.broadcast("/rooms/" + task.getRoomId(), 
            new TaskUpdateEvent(task));
    }
}
```

**2. Reliability Prediction**
```java
// Machine Learning for reliability forecasting
public class ReliabilityPredictor {
    private Model mlModel;  // Trained ML model
    
    public PredictionResult predictFutureReliability(Member member, ProjectRoom room) {
        List<Double> historicalScores = getHistoricalScores(member, room);
        List<ActivityLog> activities = getActivities(member);
        
        return mlModel.predict(historicalScores, activities);
    }
}
```

**3. Anomaly Detection**
```java
public class AnomalyDetector {
    public boolean isAnomalousActivity(Member member, ActivityLog log) {
        double normalActivityRate = calculateNormalRate(member);
        double currentRate = calculateCurrentRate(member);
        
        // Detect if activity suddenly drops or spikes
        return Math.abs(currentRate - normalActivityRate) > THRESHOLD;
    }
}
```

**4. Team Composition Optimization**
```java
public class TeamOptimizer {
    public List<Member> suggestBestTeam(List<Member> candidates, int teamSize) {
        // Find team with highest combined reliability and diversity
        // Avoid putting all high-reliability members together
        return candidates.stream()
            .sorted(by reliability, diversity, skill complementarity)
            .limit(teamSize)
            .collect(toList());
    }
}
```

---

## Conclusion

This architecture provides a **professional, scalable foundation** for the Group Project Reliability & Contribution Tracking System. Key strengths:

✅ **Clean Architecture**: Clear separation of concerns (client, server, models, services, storage)
✅ **OOP Excellence**: Proper use of inheritance, interfaces, polymorphism, and encapsulation
✅ **Thread-Safe**: Proper synchronization for concurrent client handling
✅ **Testable**: Dependency injection and interface abstraction enable unit testing
✅ **Maintainable**: Modular design makes changes easy and localized
✅ **Scalable**: File storage abstraction allows easy migration to database
✅ **Extensible**: New features (GUI, mobile, analytics) can be added without core changes

The system demonstrates all required Java concepts while maintaining professional coding standards suitable for a university final project.

---

## Document History

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | 2026-05-07 | Senior Architect | Initial complete architecture design |

---

**END OF ARCHITECTURE DOCUMENT**
