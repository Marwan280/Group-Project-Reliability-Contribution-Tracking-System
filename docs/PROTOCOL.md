# Communication Protocol Design

## Overview

This document specifies the complete communication protocol for the Group Project Reliability & Contribution Tracking System. The protocol uses **pipe-delimited text messages** transmitted over TCP sockets for simplicity and human readability.

---

## Message Format

### General Format

```
REQUEST:  COMMAND|param1|param2|param3|...
RESPONSE: STATUS|data1|data2|...
```

### Status Codes

- **SUCCESS**: Command executed successfully, response contains data
- **ERROR**: Command failed, response contains error details
- **NOTIFICATION**: Server-initiated message to client (not response)

### Example Exchange

```
CLIENT → SERVER:  LOGIN|alice|myPassword123
SERVER → CLIENT:  SUCCESS|U001|alice|alice@university.edu|MEMBER|false
```

---

## Authentication Protocol

### REGISTER Command

**Purpose**: Create new user account

**Request Format**:
```
REGISTER|username|password|email|role
```

**Parameters**:
- `username`: Unique login name (3-20 chars, alphanumeric + underscore)
- `password`: Minimum 6 characters (ideally hashed on client-side)
- `email`: Valid email format
- `role`: MEMBER or LEADER

**Response (Success)**:
```
SUCCESS|userId|username|email|role|isLeader
```

**Response (Error)**:
```
ERROR|INVALID_EMAIL|Email format is invalid
ERROR|USERNAME_TAKEN|Username is already registered
ERROR|WEAK_PASSWORD|Password does not meet requirements
ERROR|INVALID_ROLE|Role must be MEMBER or LEADER
ERROR|DUPLICATE_EMAIL|Email already registered
```

**Example**:
```
REQUEST:  REGISTER|alice_smith|Password123|alice@university.edu|MEMBER
RESPONSE: SUCCESS|U001|alice_smith|alice@university.edu|MEMBER|false
```

---

### LOGIN Command

**Purpose**: Authenticate user and create session

**Request Format**:
```
LOGIN|username|password
```

**Parameters**:
- `username`: Registered username
- `password`: User's password

**Response (Success)**:
```
SUCCESS|userId|username|email|role|isLeader
```

**Response (Error)**:
```
ERROR|INVALID_CREDENTIALS|Username or password is incorrect
ERROR|ACCOUNT_INACTIVE|Account has been disabled
ERROR|ACCOUNT_NOT_FOUND|User account does not exist
```

**Example**:
```
REQUEST:  LOGIN|alice_smith|Password123
RESPONSE: SUCCESS|U001|alice_smith|alice@university.edu|MEMBER|false
```

---

### LOGOUT Command

**Purpose**: End user session

**Request Format**:
```
LOGOUT|userId
```

**Parameters**:
- `userId`: User's unique ID

**Response**:
```
SUCCESS|User logged out successfully
```

**Example**:
```
REQUEST:  LOGOUT|U001
RESPONSE: SUCCESS|User logged out successfully
```

---

## Project Room Protocol

### CREATE_ROOM Command

**Purpose**: Create new project room (Leaders only)

**Request Format**:
```
CREATE_ROOM|leaderId|roomName|description
```

**Parameters**:
- `leaderId`: ID of user creating room (must be Leader)
- `roomName`: Display name for room
- `description`: Room purpose/details

**Response (Success)**:
```
SUCCESS|roomId|roomName|leaderId|createdDate
```

**Response (Error)**:
```
ERROR|INVALID_LEADER|User is not a leader
ERROR|ROOM_EXISTS|Room with this name already exists
ERROR|INVALID_NAME|Room name must be 3-50 characters
```

**Example**:
```
REQUEST:  CREATE_ROOM|L001|Mobile App Team|Build iOS and Android applications
RESPONSE: SUCCESS|R001|Mobile App Team|L001|2026-05-07 09:00:00
```

---

### JOIN_ROOM Command

**Purpose**: Add user to project room

**Request Format**:
```
JOIN_ROOM|userId|roomId
```

**Parameters**:
- `userId`: User joining room
- `roomId`: Target room

**Response (Success)**:
```
SUCCESS|roomId|roomName|memberCount|taskCount
```

**Response (Error)**:
```
ERROR|ROOM_FULL|Room has reached maximum members
ERROR|ROOM_NOT_FOUND|Room does not exist
ERROR|ALREADY_MEMBER|User is already in this room
ERROR|ROOM_INACTIVE|Room is no longer active
```

**Example**:
```
REQUEST:  JOIN_ROOM|U001|R001
RESPONSE: SUCCESS|R001|Mobile App Team|5|8
```

**Server Action**:
- Broadcast to room members: `NOTIFICATION|MEMBER_JOINED|R001|U001|alice_smith|6`

---

### LEAVE_ROOM Command

**Purpose**: Remove user from project room

**Request Format**:
```
LEAVE_ROOM|userId|roomId
```

**Parameters**:
- `userId`: User leaving
- `roomId`: Room to leave

**Response (Success)**:
```
SUCCESS|User left room successfully
```

**Response (Error)**:
```
ERROR|NOT_MEMBER|User is not in this room
ERROR|ROOM_NOT_FOUND|Room does not exist
ERROR|LEADER_CANNOT_LEAVE|Leader cannot leave their own room
```

---

### GET_ROOMS Command

**Purpose**: Get list of available rooms

**Request Format**:
```
GET_ROOMS|userId
```

**Parameters**:
- `userId`: User requesting list

**Response (Success)**:
```
SUCCESS|roomId1:roomName1:memberCount1:leaderId1|roomId2:roomName2:memberCount2:leaderId2|...
```

**Response (Error)**:
```
ERROR|USER_NOT_FOUND|User does not exist
```

**Example Response**:
```
SUCCESS|R001:Mobile App Team:5:L001|R002:Database Team:4:L001|R003:Testing Team:3:L002
```

---

### GET_ROOM_MEMBERS Command

**Purpose**: Get list of members in a room

**Request Format**:
```
GET_ROOM_MEMBERS|roomId
```

**Parameters**:
- `roomId`: Target room

**Response (Success)**:
```
SUCCESS|userId1:username1:role1|userId2:username2:role2|...
```

**Example Response**:
```
SUCCESS|U001:alice_smith:MEMBER|U002:bob_johnson:MEMBER|L001:prof_williams:LEADER
```

---

## Task Protocol

### CREATE_TASK Command

**Purpose**: Create new task in room (Leaders only)

**Request Format**:
```
CREATE_TASK|leaderId|roomId|title|description|dueDate|priority
```

**Parameters**:
- `leaderId`: ID of task creator (must be Leader)
- `roomId`: Room to create task in
- `title`: Task name
- `description`: Task details
- `dueDate`: Deadline (format: YYYY-MM-DD HH:mm)
- `priority`: LOW, MEDIUM, HIGH, or CRITICAL

**Response (Success)**:
```
SUCCESS|taskId|title|dueDate|priority|status
```

**Response (Error)**:
```
ERROR|INVALID_LEADER|User is not a leader in this room
ERROR|INVALID_DATE|Due date cannot be in the past
ERROR|ROOM_NOT_FOUND|Room does not exist
ERROR|INVALID_PRIORITY|Priority must be LOW, MEDIUM, HIGH, or CRITICAL
```

**Example**:
```
REQUEST:  CREATE_TASK|L001|R001|Design Database|Create ER diagram|2026-06-01 17:00|HIGH
RESPONSE: SUCCESS|T001|Design Database|2026-06-01 17:00|HIGH|PENDING
```

**Server Action**:
- Broadcast to room: `NOTIFICATION|TASK_CREATED|T001|Design Database|HIGH`

---

### ASSIGN_TASK Command

**Purpose**: Assign task to member (Leaders only)

**Request Format**:
```
ASSIGN_TASK|taskId|memberId|leaderId
```

**Parameters**:
- `taskId`: Task to assign
- `memberId`: Member to assign to
- `leaderId`: Leader performing assignment (for verification)

**Response (Success)**:
```
SUCCESS|taskId|assignedTo|assignmentDate
```

**Response (Error)**:
```
ERROR|TASK_NOT_FOUND|Task does not exist
ERROR|MEMBER_NOT_FOUND|Member does not exist
ERROR|MEMBER_NOT_IN_ROOM|Member is not in the room
ERROR|NOT_AUTHORIZED|Only leader can assign tasks
ERROR|TASK_ALREADY_ASSIGNED|Task is already assigned
ERROR|MEMBER_OVERLOADED|Member has too many assigned tasks
```

**Example**:
```
REQUEST:  ASSIGN_TASK|T001|U001|L001
RESPONSE: SUCCESS|T001|U001|2026-05-07 10:30:00
```

**Server Actions**:
- Update task status
- Record activity log for member
- Broadcast to room: `NOTIFICATION|TASK_ASSIGNED|T001|Design Database|U001|alice_smith`
- Send direct message to assigned member

---

### COMPLETE_TASK Command

**Purpose**: Mark task as completed

**Request Format**:
```
COMPLETE_TASK|taskId|memberId
```

**Parameters**:
- `taskId`: Task to complete
- `memberId`: Member completing task (must be assignee)

**Response (Success)**:
```
SUCCESS|taskId|completionDate|pointsEarned
```

**Response (Error)**:
```
ERROR|TASK_NOT_FOUND|Task does not exist
ERROR|NOT_ASSIGNED_TO_USER|Task is not assigned to this user
ERROR|TASK_ALREADY_COMPLETED|Task is already completed
ERROR|TASK_OVERDUE|Task is overdue (still record completion)
```

**Example**:
```
REQUEST:  COMPLETE_TASK|T001|U001
RESPONSE: SUCCESS|T001|2026-05-07 14:30:00|10
```

**Server Actions**:
- Mark task completed
- Award contribution points
- Record activity log
- Update member's reliability score
- Broadcast: `NOTIFICATION|TASK_COMPLETED|T001|Design Database|U001|10`

---

### UPDATE_TASK_STATUS Command

**Purpose**: Update task status (Leaders only)

**Request Format**:
```
UPDATE_TASK_STATUS|taskId|newStatus|leaderId
```

**Parameters**:
- `taskId`: Task to update
- `newStatus`: PENDING, IN_PROGRESS, COMPLETED, or OVERDUE
- `leaderId`: Leader performing update

**Response (Success)**:
```
SUCCESS|taskId|newStatus|previousStatus
```

**Response (Error)**:
```
ERROR|TASK_NOT_FOUND|Task does not exist
ERROR|INVALID_STATUS|Status not recognized
ERROR|NOT_AUTHORIZED|Only leader can update status
ERROR|INVALID_TRANSITION|Cannot change from completed status
```

---

### GET_TASKS Command

**Purpose**: Get tasks for user or room

**Request Format**:
```
GET_TASKS|userId|roomId|filter
```

**Parameters**:
- `userId`: User requesting tasks
- `roomId`: Room to get tasks from (or "*" for all rooms)
- `filter`: ALL, ASSIGNED, COMPLETED, OVERDUE, PENDING

**Response (Success)**:
```
SUCCESS|taskId1:title1:status1:dueDate1:assignedTo1|taskId2:title2:status2:dueDate2:assignedTo2|...
```

**Example Response**:
```
SUCCESS|T001:Design Database:COMPLETED:2026-06-01 17:00:U001|T002:Implement API:IN_PROGRESS:2026-06-10 17:00:U002|T003:Write Tests:PENDING:2026-06-15 17:00:NULL
```

---

## Reporting & Analytics Protocol

### GET_RELIABILITY_SCORE Command

**Purpose**: Calculate and retrieve member's reliability score

**Request Format**:
```
GET_RELIABILITY_SCORE|memberId|roomId|requestorId
```

**Parameters**:
- `memberId`: Member to score
- `roomId`: Room context
- `requestorId`: User requesting (must be leader or the member)

**Response (Success)**:
```
SUCCESS|memberId|score|level|completionRate|loginFrequency|activityDays|inactiveDays
```

**Response (Error)**:
```
ERROR|MEMBER_NOT_FOUND|Member does not exist
ERROR|NOT_IN_ROOM|Member is not in this room
ERROR|NOT_AUTHORIZED|Only leader or member can view score
```

**Example Response**:
```
SUCCESS|U001|85.5|GOOD|0.80|18|25|2
```

**Score Components**:
- `score`: 0.0-100.0 overall score
- `level`: EXCELLENT, GOOD, AVERAGE, POOR, UNRELIABLE
- `completionRate`: Percentage of assigned tasks completed
- `loginFrequency`: Number of logins in period
- `activityDays`: Days with activity
- `inactiveDays`: Days since last activity

---

### GET_ROOM_REPORT Command

**Purpose**: Generate team statistics and member scores (Leaders only)

**Request Format**:
```
GET_ROOM_REPORT|roomId|leaderId
```

**Parameters**:
- `roomId`: Room to report on
- `leaderId`: Leader requesting (must own room)

**Response (Success)**:
```
SUCCESS|roomId|memberCount|taskCount|averageScore|completionRate|reportData
```

**Response Format Details**:
```
reportData = member1_id:member1_score:member1_level|member2_id:member2_score:member2_level|...
```

**Response (Error)**:
```
ERROR|ROOM_NOT_FOUND|Room does not exist
ERROR|NOT_AUTHORIZED|Only leader of this room can request report
```

**Example Response**:
```
SUCCESS|R001|5|8|78.5|0.85|U001:85.5:GOOD|U002:72.0:GOOD|U003:68.0:AVERAGE|U004:45.0:POOR|U005:92.0:EXCELLENT
```

---

### GET_ACTIVITY_LOG Command

**Purpose**: Retrieve activity history

**Request Format**:
```
GET_ACTIVITY_LOG|userId|roomId|daysBack|requestorId
```

**Parameters**:
- `userId`: User to get logs for
- `roomId`: Room context (or "*" for all rooms)
- `daysBack`: Number of days to look back (0 = today only)
- `requestorId`: User requesting (must be leader or the user)

**Response (Success)**:
```
SUCCESS|logEntry1:timestamp1:type1:description1|logEntry2:timestamp2:type2:description2|...
```

**Example Response**:
```
SUCCESS|LOGIN:2026-05-07 09:00:00:User logged in|TASK_ASSIGNED:2026-05-07 10:30:00:Assigned task T001|TASK_COMPLETED:2026-05-07 14:30:00:Completed task T001
```

---

## Notification Protocol

### Server-Initiated Notifications

Servers send notifications to relevant clients without waiting for request. Format:

```
NOTIFICATION|notificationType|data
```

---

### MEMBER_JOINED Notification

**Sent to**: All members in room

**Format**:
```
NOTIFICATION|MEMBER_JOINED|roomId|memberId|username|newMemberCount
```

**Example**:
```
NOTIFICATION|MEMBER_JOINED|R001|U005|charlie_brown|6
```

---

### MEMBER_LEFT Notification

**Sent to**: All members in room

**Format**:
```
NOTIFICATION|MEMBER_LEFT|roomId|memberId|username|newMemberCount
```

---

### TASK_CREATED Notification

**Sent to**: All members in room

**Format**:
```
NOTIFICATION|TASK_CREATED|taskId|title|priority|dueDate
```

**Example**:
```
NOTIFICATION|TASK_CREATED|T001|Design Database|HIGH|2026-06-01 17:00
```

---

### TASK_ASSIGNED Notification

**Sent to**: 
- Assigned member (direct message)
- All room members

**Format**:
```
NOTIFICATION|TASK_ASSIGNED|taskId|title|assignedTo|assigneeName
```

**Example**:
```
NOTIFICATION|TASK_ASSIGNED|T001|Design Database|U001|alice_smith
```

---

### TASK_COMPLETED Notification

**Sent to**: All members in room

**Format**:
```
NOTIFICATION|TASK_COMPLETED|taskId|title|completedBy|pointsEarned
```

**Example**:
```
NOTIFICATION|TASK_COMPLETED|T001|Design Database|U001|10
```

---

### SCORE_UPDATED Notification

**Sent to**: The member whose score changed

**Format**:
```
NOTIFICATION|SCORE_UPDATED|memberId|roomId|newScore|previousScore|newLevel
```

**Example**:
```
NOTIFICATION|SCORE_UPDATED|U001|R001|85.5|80.0|GOOD
```

---

### TASK_OVERDUE Notification

**Sent to**: Task assignee and all leaders in room

**Format**:
```
NOTIFICATION|TASK_OVERDUE|taskId|title|dueDate|assignedTo
```

---

## Error Response Format

### Standard Error Response

```
ERROR|errorCode|errorMessage|details
```

**Standard Error Codes**:
- `INVALID_COMMAND`: Command not recognized
- `INVALID_PARAMS`: Missing or malformed parameters
- `AUTHENTICATION_REQUIRED`: User must be logged in
- `AUTHORIZATION_FAILED`: Insufficient permissions
- `NOT_FOUND`: Requested resource not found
- `ALREADY_EXISTS`: Resource already exists
- `INVALID_STATE`: Resource in invalid state for operation
- `SERVER_ERROR`: Unexpected server error
- `TIMEOUT`: Operation timed out

---

## Connection & Session Management

### Connection Lifecycle

```
CLIENT                      SERVER
  │                           │
  ├──── Connect ─────────────>│
  │     (TCP)                 │
  │                           │ Create ClientHandler
  │                           │ Start thread
  │                           │
  ├──── LOGIN ───────────────>│
  │                           │ Verify credentials
  │<──── SUCCESS ─────────────┤
  │                           │ Register in sessions
  │                           │
  ├──── Commands ────────────>│
  │<──── Responses ───────────┤
  │<──── Notifications ───────┤
  │                           │
  ├──── LOGOUT ───────────────>│
  │<──── SUCCESS ─────────────┤
  │                           │ Unregister session
  │                           │
  ├──── Close ────────────────>│
  │     (EOF)                 │ Cleanup & exit thread
```

### Session Timeout

- No activity for 30 minutes → automatic logout
- Client responsible for sending keep-alives if needed
- Server may close idle connections

---

## Message Parsing Examples

### Example 1: Register & Login Sequence

```
C: REGISTER|john_doe|SecurePass123|john@uni.edu|MEMBER
S: SUCCESS|U003|john_doe|john@uni.edu|MEMBER|false

C: LOGIN|john_doe|SecurePass123
S: SUCCESS|U003|john_doe|john@uni.edu|MEMBER|false

C: GET_ROOMS|U003
S: SUCCESS|R001:Mobile App:5:L001|R002:Database:4:L001

C: JOIN_ROOM|U003|R001
S: SUCCESS|R001|Mobile App|6|8

S: NOTIFICATION|MEMBER_JOINED|R001|U003|john_doe|6
```

### Example 2: Task Assignment Sequence

```
C: GET_TASKS|U003|R001|PENDING
S: SUCCESS|T001:Design DB:PENDING:2026-06-01 17:00:NULL|T002:Implement API:PENDING:2026-06-10 17:00:NULL

C: ASSIGN_TASK|T001|U003|L001
S: SUCCESS|T001|U003|2026-05-07 11:00:00

S: NOTIFICATION|TASK_ASSIGNED|T001|Design DB|U003|john_doe

C: GET_RELIABILITY_SCORE|U003|R001|U003
S: SUCCESS|U003|65.0|AVERAGE|0.40|3|12|8
```

---

## Protocol Extension Points

The protocol is designed for future extension:

1. **New Commands**: Add new COMMAND names
2. **New Notifications**: Add new NOTIFICATION types
3. **New Parameters**: Commands can be extended with optional params
4. **Versioning**: Future protocol versions can include version number

Example future extension:
```
PROTOCOL_VERSION|2.0

COMMAND|param1|param2|param3|...|version=2.0
```

---

## Implementation Notes

1. **Pipe Character Handling**: If data contains pipe (|), escape as %PIPE%
2. **Newline Handling**: Messages end with \n
3. **Encoding**: All messages UTF-8
4. **Timeouts**: 30-second timeout on socket reads
5. **Buffer Size**: Maximum message size 64KB
6. **Queue**: Server queues messages if client slow (up to 1000 messages)

---

## Testing the Protocol

To test protocol manually:

```bash
# Terminal 1: Start server
java -cp bin server.Server

# Terminal 2: Connect with netcat
nc localhost 9999

# Type messages manually:
LOGIN|alice_smith|Password123
<enter>

# Read response
SUCCESS|U001|alice_smith|alice@university.edu|MEMBER|false
```

