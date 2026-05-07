# Project Folder & Package Structure Guide

## Directory Layout

```
GroupProjectReliabilitySystem/
│
├── src/
│   ├── client/
│   │   ├── Client.java
│   │   ├── ClientController.java
│   │   └── ClientMenu.java
│   │
│   ├── server/
│   │   ├── Server.java
│   │   ├── ClientHandler.java
│   │   └── ServerController.java
│   │
│   ├── models/
│   │   ├── User.java
│   │   ├── Member.java
│   │   ├── Leader.java
│   │   ├── Task.java
│   │   ├── ProjectRoom.java
│   │   ├── ActivityLog.java
│   │   └── enums/
│   │       ├── TaskStatus.java
│   │       ├── Priority.java
│   │       ├── ActivityType.java
│   │       └── ReliabilityLevel.java
│   │
│   ├── interfaces/
│   │   ├── Trackable.java
│   │   ├── Reportable.java
│   │   └── Authenticatable.java
│   │
│   ├── services/
│   │   ├── AuthService.java
│   │   ├── TaskService.java
│   │   ├── RoomService.java
│   │   ├── ActivityTracker.java
│   │   └── ReliabilityCalculator.java
│   │
│   ├── storage/
│   │   ├── FileManager.java
│   │   ├── UserFileStorage.java
│   │   ├── TaskFileStorage.java
│   │   ├── RoomFileStorage.java
│   │   └── LogFileStorage.java
│   │
│   ├── exceptions/
│   │   ├── ApplicationException.java
│   │   ├── UserException.java
│   │   ├── TaskException.java
│   │   ├── RoomException.java
│   │   ├── AuthenticationException.java
│   │   ├── AuthorizationException.java
│   │   ├── FileStorageException.java
│   │   └── DuplicateUserException.java
│   │
│   └── utils/
│       ├── Constants.java
│       ├── CommandParser.java
│       ├── InputValidator.java
│       └── Logger.java
│
├── data/
│   ├── users.csv
│   ├── tasks.csv
│   ├── rooms.csv
│   └── activity_logs.csv
│
├── docs/
│   ├── ARCHITECTURE.md (This file describes the architecture)
│   ├── PROJECT_STRUCTURE.md (Folder structure guide)
│   ├── PROTOCOL.md (Communication protocol)
│   └── README.md (Quick start guide)
│
├── README.md
├── .gitignore
└── build.bat (or build.sh for Linux/Mac)
```

---

## Package-by-Package Breakdown

### 1. `client/` Package

**Purpose**: Implements client-side application logic  
**Responsible For**: User interaction, socket communication with server, local state management

#### Client.java
- **Type**: Main Class (Entry Point)
- **Purpose**: Bootstrap client application
- **Key Responsibilities**:
  - Parse command-line arguments
  - Create socket connection to server
  - Initialize ClientController
  - Start ClientMenu loop
- **Key Methods**:
  - `main(String[] args)`
  - `connect()`
  - `disconnect()`
  - `isConnected(): boolean`

#### ClientController.java
- **Type**: Controller/Coordinator Class
- **Purpose**: Orchestrate client-side business operations
- **Key Responsibilities**:
  - Maintain socket connection
  - Send commands to server
  - Receive and parse responses
  - Manage current user and room state
  - Start/stop message listener thread
- **Key Methods**:
  - `login(username, password)`
  - `register(username, password, email, role)`
  - `createRoom(name, description)`
  - `joinRoom(roomId)`
  - `createTask(title, description, deadline)`
  - `assignTask(taskId, memberId)`
  - `completeTask(taskId)`
  - `getReliabilityScore(memberId, roomId): double`
  - `sendMessage(message)`
  - `receiveMessage(): String`
- **Dependencies**:
  - `Socket` (for connection)
  - `BufferedReader`, `PrintWriter` (for I/O)

#### ClientMenu.java
- **Type**: UI/Menu Class
- **Purpose**: Present user interface via CLI
- **Key Responsibilities**:
  - Display menu options
  - Get user input
  - Display results and errors
  - Delegate actions to ClientController
- **Key Methods**:
  - `start()`
  - `showMainMenu(): int`
  - `showAuthMenu()`
  - `showRoomMenu()`
  - `showTaskMenu()`
  - `displayReliabilityReport(member, room)`
  - `getIntInput(): int`
  - `getStringInput(): String`

---

### 2. `server/` Package

**Purpose**: Implements server-side application logic  
**Responsible For**: Client connection handling, request processing, data management

#### Server.java
- **Type**: Main Class (Entry Point)
- **Purpose**: Bootstrap server application
- **Key Responsibilities**:
  - Create ServerSocket on port 9999
  - Accept incoming client connections
  - Spawn ClientHandler threads
  - Handle graceful shutdown
- **Key Methods**:
  - `main(String[] args)`
  - `start()`
  - `acceptConnections()`
  - `stop()`

#### ServerController.java
- **Type**: Coordinator/Facade Class
- **Purpose**: Orchestrate server-side services and state
- **Key Responsibilities**:
  - Initialize all services (Auth, Task, Room, Activity, Calculator)
  - Maintain registry of connected clients
  - Coordinate broadcasts and notifications
  - Provide single entry point for ClientHandler threads
- **Key Methods**:
  - `ServerController()` (constructor initializes all services)
  - `registerClientHandler(userId, handler)`
  - `unregisterClientHandler(userId)`
  - `broadcastToRoom(roomId, message)`
  - `broadcastToUser(userId, message)`
  - `broadcastToAll(message)`
  - `handleClientDisconnect(userId)`
- **Key Attributes**:
  - `authService: AuthService`
  - `taskService: TaskService`
  - `roomService: RoomService`
  - `activityTracker: ActivityTracker`
  - `reliabilityCalculator: ReliabilityCalculator`
  - `connectedClients: Map<String, ClientHandler>`

#### ClientHandler.java
- **Type**: Runnable Class (Thread)
- **Purpose**: Handle communication with single client
- **Key Responsibilities**:
  - Read commands from client socket
  - Authenticate user
  - Parse and process commands
  - Send responses back to client
  - Handle disconnections
  - One instance per connected client (runs in thread pool)
- **Key Methods**:
  - `run()` (main thread loop)
  - `readCommand(): String`
  - `sendResponse(message)`
  - `sendError(errorMessage)`
  - `authenticate()`
  - `processCommand(command)`
  - `handleLoginCommand(...)`
  - `handleRegisterCommand(...)`
  - `handleCreateRoomCommand(...)`
  - `handleCreateTaskCommand(...)`
  - `disconnect()`
- **Threading**: Implements `Runnable`, executed by ExecutorService thread pool

---

### 3. `models/` Package

**Purpose**: Domain object definitions  
**Responsible For**: Represent core business entities with their attributes and basic operations

#### User.java (Abstract)
- **Purpose**: Base class for all system users
- **Key Attributes**:
  - `userId: String` (unique ID)
  - `username: String` (login name)
  - `password: String` (hashed)
  - `email: String`
  - `joinDate: LocalDateTime`
  - `lastLogin: LocalDateTime`
  - `isActive: boolean`
- **Abstract Methods**:
  - `getReliabilityScore(): double`
  - `getContributionLevel(): String`
- **Implementing Classes**: Member, Leader

#### Member.java
- **Extends**: User
- **Purpose**: Represents regular project member
- **Additional Attributes**:
  - `assignedTasks: List<Task>`
  - `completedTasks: List<Task>`
  - `contributionPoints: int`
  - `loginFrequency: int`
  - `inactivityDays: int`
  - `currentRoom: ProjectRoom`
- **Key Methods**:
  - `assignTask(Task): void`
  - `completeTask(Task): void`
  - `getTaskCompletionRate(): double`
  - `@Override getReliabilityScore(): double`

#### Leader.java
- **Extends**: User
- **Purpose**: Represents project leader/coordinator
- **Additional Attributes**:
  - `ownedRooms: List<ProjectRoom>`
  - `createdTasks: List<Task>`
  - `managedMembers: List<Member>`
- **Key Methods**:
  - `createRoom(roomName, description): ProjectRoom`
  - `deleteRoom(roomId): void`
  - `addMemberToRoom(Member, ProjectRoom): void`
  - `createTask(...): Task`
  - `viewRoomReport(ProjectRoom): Report`
  - `@Override getReliabilityScore(): double`

#### Task.java
- **Purpose**: Represents assignable work unit
- **Key Attributes**:
  - `taskId: String` (unique ID)
  - `title: String`
  - `description: String`
  - `createdBy: String` (creator's userId)
  - `createdDate: LocalDateTime`
  - `dueDate: LocalDateTime`
  - `assignedTo: String` (member's userId, nullable)
  - `status: TaskStatus` (enum)
  - `completionDate: LocalDateTime` (nullable)
  - `priority: Priority` (enum)
  - `associatedRoom: String` (roomId)
- **Key Methods**:
  - `assignTo(memberId): void`
  - `complete(completionDate): void`
  - `updateStatus(TaskStatus): void`
  - `isOverdue(): boolean`
  - `getTimeToDeadline(): long`

#### ProjectRoom.java
- **Purpose**: Container for project team and tasks
- **Key Attributes**:
  - `roomId: String` (unique ID)
  - `roomName: String`
  - `description: String`
  - `leaderId: String`
  - `createdDate: LocalDateTime`
  - `members: List<String>` (member userIds)
  - `tasks: List<String>` (task ids)
  - `isActive: boolean`
  - `maxMembers: int`
- **Key Methods**:
  - `addMember(memberId): boolean`
  - `removeMember(memberId): boolean`
  - `isMember(memberId): boolean`
  - `addTask(taskId): void`
  - `getTaskCount(): int`
  - `getMemberCount(): int`
  - `isLeader(userId): boolean`

#### ActivityLog.java
- **Purpose**: Records user activities for audit trail
- **Key Attributes**:
  - `logId: String` (unique ID)
  - `userId: String` (who performed action)
  - `roomId: String` (context)
  - `activityType: ActivityType` (enum)
  - `description: String` (human-readable)
  - `timestamp: LocalDateTime`
  - `metadata: Map<String, String>` (flexible context)
- **Key Methods**:
  - `addMetadata(key, value): void`
  - `isRecentActivity(hours): boolean`
  - `toCSVFormat(): String` (for persistence)

#### enums/ Package
- `TaskStatus.java`: PENDING, IN_PROGRESS, COMPLETED, OVERDUE
- `Priority.java`: LOW, MEDIUM, HIGH, CRITICAL
- `ActivityType.java`: LOGIN, LOGOUT, TASK_CREATED, TASK_COMPLETED, etc.
- `ReliabilityLevel.java`: EXCELLENT, GOOD, AVERAGE, POOR, UNRELIABLE

---

### 4. `interfaces/` Package

**Purpose**: Define contracts for pluggable behaviors  
**Responsible For**: Establish contracts that implementations must follow

#### Trackable.java
- **Purpose**: Contract for activity tracking capability
- **Methods**:
  - `recordActivity(ActivityLog): void`
  - `getActivityHistory(): List<ActivityLog>`
  - `getLastActivity(): ActivityLog`
  - `getActivityCount(): int`
- **Implementing Classes**: User, Task, ProjectRoom

#### Reportable.java
- **Purpose**: Contract for reporting capability
- **Methods**:
  - `generateReport(): Report`
  - `getStatistics(): Statistics`
  - `exportAsCSV(): String`
- **Implementing Classes**: Member, Leader, ProjectRoom

#### Authenticatable.java
- **Purpose**: Contract for authentication capability
- **Methods**:
  - `authenticate(password): boolean`
  - `isAuthenticated(): boolean`
  - `logout(): void`
  - `hasPermission(action): boolean`
- **Implementing Classes**: User (and subclasses)

---

### 5. `services/` Package

**Purpose**: Business logic layer  
**Responsible For**: Orchestrate operations across models and storage, implement use cases

#### AuthService.java
- **Purpose**: Handle authentication and registration
- **Key Attributes**:
  - `userStorage: UserFileStorage` (dependency injection)
  - `currentSessions: Map<String, User>` (in-memory session map)
- **Key Methods**:
  - `register(username, password, email, role): User`
  - `login(username, password): User`
  - `logout(userId): void`
  - `validateCredentials(username, password): boolean`
  - `isUsernameAvailable(username): boolean`
  - `isUserOnline(userId): boolean`

#### TaskService.java
- **Purpose**: Manage task lifecycle and operations
- **Key Attributes**:
  - `taskStorage: TaskFileStorage`
  - `roomService: RoomService` (for context)
  - `activityTracker: ActivityTracker`
- **Key Methods**:
  - `createTask(title, description, creator, dueDate, room): Task`
  - `assignTask(taskId, memberId): void`
  - `completeTask(taskId): void`
  - `getTasksByRoom(roomId): List<Task>`
  - `getTasksByAssignee(memberId): List<Task>`
  - `getOverdueTasks(): List<Task>`
  - `updateTaskStatus(taskId, newStatus): void`

#### RoomService.java
- **Purpose**: Manage project rooms and membership
- **Key Attributes**:
  - `roomStorage: RoomFileStorage`
  - `rooms: Map<String, ProjectRoom>` (in-memory cache)
- **Key Methods**:
  - `createRoom(roomName, description, leaderId): ProjectRoom`
  - `addMemberToRoom(memberId, roomId): void`
  - `removeMemberFromRoom(memberId, roomId): void`
  - `getMembers(roomId): List<String>`
  - `getRoomsByLeader(leaderId): List<ProjectRoom>`
  - `isRoomFull(roomId): boolean`

#### ActivityTracker.java
- **Purpose**: Record and manage activity logs
- **Key Attributes**:
  - `logStorage: LogFileStorage`
  - `activityBuffer: Queue<ActivityLog>` (async buffer)
  - `flushThread: Thread` (periodic persistence)
- **Key Methods**:
  - `recordActivity(userId, roomId, activityType, description): void`
  - `getActivitiesForUser(userId): List<ActivityLog>`
  - `getRecentActivities(hours): List<ActivityLog>`
  - `flushActivitiesToDisk(): void`
  - `getUserActivityCount(userId, hours): int`

#### ReliabilityCalculator.java
- **Purpose**: Calculate reliability scores
- **Key Attributes**:
  - Weighting constants (TASK_COMPLETION_WEIGHT, LOGIN_FREQUENCY_WEIGHT, etc.)
- **Key Methods**:
  - `calculateReliabilityScore(Member, ProjectRoom): double`
  - `getReliabilityLevel(score): ReliabilityLevel`
  - `getScoreBreakdown(Member, ProjectRoom): ScoreBreakdown`
  - `calculateTaskCompletionScore(Member, ProjectRoom): double`
  - `calculateLoginFrequencyScore(Member, ProjectRoom): double`
  - `calculateActivityConsistencyScore(Member, ProjectRoom): double`

---

### 6. `storage/` Package

**Purpose**: Data persistence layer  
**Responsible For**: Read/write operations to files, abstract storage implementation

#### FileManager.java (Abstract)
- **Purpose**: Base class for file I/O operations
- **Key Attributes**:
  - `dataDirectory: String` (path to data/ folder)
  - `charset: Charset` (UTF-8)
  - `lock: Object` (file access synchronization)
- **Abstract Methods**:
  - `parseCSVLine(line): T` (parse CSV to object)
  - `formatToCSVLine(data): String` (format object to CSV)
- **Concrete Methods**:
  - `readFile(filename): List<String>`
  - `writeFile(filename, lines): void`
  - `appendFile(filename, line): void`
  - `fileExists(filename): boolean`
  - `createBackup(filename): void`

#### UserFileStorage.java
- **Extends**: FileManager
- **Purpose**: Persist users to users.csv
- **Key Attributes**:
  - `userCache: Map<String, User>`
- **Key Methods**:
  - `loadAllUsers(): List<User>`
  - `getUserById(userId): User`
  - `saveUser(user): void`
  - `updateUser(user): void`
  - `deleteUser(userId): void`
  - `getAllMembers(): List<Member>`
  - `getAllLeaders(): List<Leader>`

#### TaskFileStorage.java
- **Extends**: FileManager
- **Purpose**: Persist tasks to tasks.csv
- **Key Methods**:
  - `loadAllTasks(): List<Task>`
  - `getTaskById(taskId): Task`
  - `saveTask(task): void`
  - `updateTask(task): void`
  - `getTasksByRoom(roomId): List<Task>`
  - `getTasksByStatus(status): List<Task>`

#### RoomFileStorage.java
- **Extends**: FileManager
- **Purpose**: Persist rooms to rooms.csv
- **Key Methods**:
  - `loadAllRooms(): List<ProjectRoom>`
  - `getRoomById(roomId): ProjectRoom`
  - `saveRoom(room): void`
  - `updateRoom(room): void`
  - `getRoomsByLeader(leaderId): List<ProjectRoom>`

#### LogFileStorage.java
- **Extends**: FileManager
- **Purpose**: Persist activity logs to activity_logs.csv (append-only)
- **Key Methods**:
  - `appendLog(log): void`
  - `appendLogs(logs): void` (batch)
  - `getLogsByUser(userId): List<ActivityLog>`
  - `getLogsByRoom(roomId): List<ActivityLog>`
  - `getLogsBetween(start, end): List<ActivityLog>`
  - `archiveOldLogs(retentionDays): void`

---

### 7. `exceptions/` Package

**Purpose**: Custom exception hierarchy  
**Responsible For**: Provide meaningful error handling and recovery

#### ApplicationException.java
- **Purpose**: Base exception for all application errors
- **Extends**: `Exception`

#### UserException.java, TaskException.java, etc.
- **Purpose**: Domain-specific exceptions
- **Extends**: `ApplicationException`

#### Specialized Exceptions
- `DuplicateUserException`: Duplicate username/email
- `UserNotFoundException`: User not found
- `InvalidCredentialsException`: Wrong password
- `TaskNotFoundException`: Task not found
- `RoomFullException`: Room capacity exceeded
- `FileStorageException`: File I/O errors
- `AuthenticationException`: Auth failed
- `AuthorizationException`: Permission denied

---

### 8. `utils/` Package

**Purpose**: Utility/helper classes  
**Responsible For**: Common functionality, constants, validation

#### Constants.java
- **Purpose**: System-wide constants
- **Key Constants**:
  - `SERVER_PORT = 9999`
  - `THREAD_POOL_SIZE = 20`
  - `DATA_DIRECTORY = "data/"`
  - `MAX_INACTIVE_DAYS = 14`
  - `TASK_COMPLETION_WEIGHT = 0.40`
  - `LOGIN_FREQUENCY_WEIGHT = 0.25`
  - etc.

#### CommandParser.java
- **Purpose**: Parse client commands from pipe-delimited format
- **Key Methods**:
  - `parseCommand(message): Command`
  - `extractParams(message): List<String>`
  - `validateCommand(command): boolean`

#### InputValidator.java
- **Purpose**: Validate user inputs
- **Key Methods**:
  - `validateEmail(email): void` (throws exception if invalid)
  - `validateUsername(username): void`
  - `validatePassword(password): void`
  - `validateDate(date): void`
  - `isValidFormat(...): boolean`

#### Logger.java
- **Purpose**: Logging utility
- **Key Methods**:
  - `info(message): void`
  - `warn(message): void`
  - `error(message, exception): void`
  - `debug(message): void`

---

## Design Principles Applied

### Separation of Concerns
- **client/**: Only client UI and socket communication
- **server/**: Only server management and request handling
- **models/**: Only domain object definitions
- **services/**: Only business logic (no UI, no file I/O directly)
- **storage/**: Only persistence operations
- **utils/**: Only helpers and constants

### Single Responsibility
- Each class has one clear reason to change
- AuthService only handles auth, not tasks or rooms
- TaskFileStorage only handles task persistence, not user persistence
- ClientHandler only handles one client's communication

### DRY (Don't Repeat Yourself)
- FileManager base class eliminates duplicate file logic
- Constants centralized in one place
- Validation logic in InputValidator, not scattered

### Dependency Injection
- Services receive storage dependencies in constructor
- Easy to swap implementations (FileManager → DatabaseManager)
- Testable: can inject mock storage

### Thread Safety
- synchronized blocks for shared resources
- Atomic counters for ID generation
- Proper cleanup in finally blocks

---

## Compilation & Execution

### Compile
```bash
javac -d bin src/**/*.java
```

### Run Server
```bash
java -cp bin server.Server
```

### Run Client
```bash
java -cp bin client.Client
```

---

## Next Steps

Once this architecture is approved:
1. Create all package directories
2. Create interface stubs for all classes
3. Implement models (User, Task, etc.)
4. Implement storage layer
5. Implement services
6. Implement server (Server, ServerController, ClientHandler)
7. Implement client (Client, ClientController, ClientMenu)
8. Comprehensive testing

