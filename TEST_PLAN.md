# DRS-Enhanced - Test Plan

Test environment: Windows 11, JDK 25, JavaFX SDK 25.0.3, MySQL 8.0 (localhost), JUnit 5.
Automated tests are run with `test.bat` (39 tests). System tests were run against the live
server and database.

Result summary: **39 / 39 automated tests passed, all system tests passed.**

## 1. Automated unit tests (JUnit 5)

### 1.1 UserTest (7 tests)

| ID | Test | Input data | Expected result | Actual result |
|----|------|------------|-----------------|---------------|
| U1 | testConstructorAndGetters | User("testuser", "pass123", "Test User", "test@drs.gov", ADMIN) | All getters return the constructor values | As expected - PASS |
| U2 | testSetters | setPassword("newpass"), setEmail("new@email.com") | Getters return the updated values | As expected - PASS |
| U3 | testAuthenticateCorrectPassword | stored "secret", input "secret" | authenticate returns true | As expected - PASS |
| U4 | testAuthenticateWrongPassword | stored "secret", input "wrong" | authenticate returns false | As expected - PASS |
| U5 | testAuthenticateEmptyPassword | stored "secret", input "" | authenticate returns false | As expected - PASS |
| U6 | testToString | User "Alice Smith", COORDINATOR | toString contains "Alice Smith" and "Response Coordinator" | As expected - PASS |
| U7 | testUserRoleDisplayName | ADMIN, PUBLIC_USER, DISPATCHER | Display names "System Administrator", "Public User", "Dispatcher" | As expected - PASS |

### 1.2 DisasterReportTest (12 tests)

| ID | Test | Input data | Expected result | Actual result |
|----|------|------------|-----------------|---------------|
| D1 | testDefaultConstructor | new DisasterReport() | Status SUBMITTED, empty department list, timestamps set | As expected - PASS |
| D2 | testParameterisedConstructor | Full report (hurricane, CRITICAL, Miami, 5000 affected, injuries, damage) | All getters return the constructor values | As expected - PASS |
| D3 | testAutoIncrementingId | Two reports created in sequence | Second ID = first ID + 1 | As expected - PASS |
| D4 | testSettersUpdateLastUpdated | setStatus / setAssessmentNotes | lastUpdated timestamp is refreshed | As expected - PASS |
| D5 | testPriorityScoreCriticalWithInjuries | CRITICAL, injuries, damage, 5000 affected | Lowest (most urgent) score, minimum 1 | As expected - PASS |
| D6 | testPriorityScoreLowNoImpact | LOW, no injuries, no damage, 0 affected | High (least urgent) score = 40 | As expected - PASS |
| D7 | testPriorityScoreMediumModerateImpact | MEDIUM, injuries, 150 affected | Score 30 - 5 - 3 = 22 | As expected - PASS |
| D8 | testAddDepartmentPreventsDuplicates | addDepartment(HOSPITAL) twice | Department list contains HOSPITAL once | As expected - PASS |
| D9 | testRemoveDepartment | add then removeDepartment(HOSPITAL) | Department list is empty | As expected - PASS |
| D10 | testStatusTransition | SUBMITTED -> UNDER_REVIEW -> ASSESSED | Status follows each transition | As expected - PASS |
| D11 | testToStringFormat | Report with known values | toString contains formatted ID "DR-", type, severity | As expected - PASS |
| D12 | testFormattedDateTime | Newly created report | Formatted as yyyy-MM-dd HH:mm:ss | As expected - PASS |

### 1.3 ShelterTest - new feature 1 (7 tests)

| ID | Test | Input data | Expected result | Actual result |
|----|------|------------|-----------------|---------------|
| S1 | testConstructorAndGetters | Shelter("City Hall", "1 Main St", "Miami", 300) | All getters return values; occupancy 0; status OPEN | As expected - PASS |
| S2 | testAvailableSpace | capacity 100, occupancy 40 | Available space 60 | As expected - PASS |
| S3 | testOccupancyClampedToCapacity | capacity 100, setCurrentOccupancy(250) | Occupancy clamped to 100, available 0 | As expected - PASS |
| S4 | testOccupancyClampedToZero | setCurrentOccupancy(-10) | Occupancy clamped to 0 | As expected - PASS |
| S5 | testStatusChangesWithOccupancy | capacity 50: occupancy 50 then 30 | Status FULL then OPEN automatically | As expected - PASS |
| S6 | testClosedShelterStaysClosed | status CLOSED, setCurrentOccupancy(10) | Status remains CLOSED | As expected - PASS |
| S7 | testToString | shelter id 7, "Community Hall", Houston | toString contains "SH-007", name, city, "Open" | As expected - PASS |

### 1.4 ResourceRequestTest - new feature 2 (5 tests)

| ID | Test | Input data | Expected result | Actual result |
|----|------|------------|-----------------|---------------|
| R1 | testConstructorAndGetters | ResourceRequest(1001, DRINKING_WATER, 500, "dispatcher") | All getters return values; status REQUESTED; timestamp set | As expected - PASS |
| R2 | testInitialStatusIsRequested | new ResourceRequest() | Status REQUESTED | As expected - PASS |
| R3 | testStatusWorkflow | setStatus APPROVED then DELIVERED | Status follows the workflow | As expected - PASS |
| R4 | testSetters | id 12, report 1002, POWER_GENERATORS, qty 3, "admin" | Getters return the updated values | As expected - PASS |
| R5 | testToString | request id 5 for report 1001, FOOD_SUPPLIES | toString contains "RQ-005", "DR-1001", "Food Supplies", "Requested" | As expected - PASS |

### 1.5 SecurityUtilTest (8 tests)

| ID | Test | Input data | Expected result | Actual result |
|----|------|------------|-----------------|---------------|
| C1 | testHashIsDeterministic | "admin123" hashed twice with same salt | Identical hashes | As expected - PASS |
| C2 | testDifferentSaltsDifferentHashes | "admin123" with two random salts | Different hashes | As expected - PASS |
| C3 | testVerifyCorrectPassword | hash of "secret", verify "secret" | verifyPassword returns true | As expected - PASS |
| C4 | testVerifyWrongPassword | hash of "secret", verify "wrong" | verifyPassword returns false | As expected - PASS |
| C5 | testHashIsNotPlainText | hash of "admin123" | Hash differs from the plain text | As expected - PASS |
| C6 | testEncryptDecryptRoundTrip | encrypt then decrypt "555-1001" | Decrypted text equals the original | As expected - PASS |
| C7 | testEncryptedValueIsNotPlainText | encrypt "john@email.com" | Cipher text differs from the plain text | As expected - PASS |
| C8 | testEncryptDecryptNull | encrypt(null), decrypt(null) | Both return null without an exception | As expected - PASS |

## 2. System and integration tests (client - server - MySQL)

| ID | Test | Input data | Expected result | Actual result |
|----|------|------------|-----------------|---------------|
| I1 | Server start, programmatic database creation | First server start with empty MySQL | Database drs_enhanced and 8 tables created; users, departments, reports, shelters seeded | All 8 tables present in MySQL; seed rows confirmed - PASS |
| I2 | Database-generated IDs | Seeded reports | report_id values generated by auto-increment from 1001 | IDs 1001, 1002, 1003 - PASS |
| I3 | Password security at rest | users table queried directly | password_hash column holds salted SHA-256 hashes, not plain text | Base64 hashes stored (e.g. "dBx87XTD9llW...") - PASS |
| I4 | Contact data encryption at rest | reports table queried directly | reporter_phone column holds AES cipher text | "NuaxfruUKZ8JCK3RmPMq/w==" stored instead of "555-1001" - PASS |
| I5 | Request rejected before login | GET_REPORTS sent without a session | Server responds "Not logged in", no data returned | Empty list returned - PASS |
| I6 | Login (valid) | username "public", password "pub123" | User object returned with PUBLIC_USER role; AUTH audit entry written | Logged in as Public User - PASS |
| I7 | Submit report through all three tiers | Flood report, Brisbane, 1500 affected, injuries | Report saved in MySQL with a database-generated ID; REPORT audit entry written | Saved as DR-1004 - PASS |
| I8 | Access rights enforced (deny) | Public user sends ADD_SHELTER | Server refuses: "Access denied: shelter management requires a coordinator role" | Denied with that message - PASS |
| I9 | Access rights enforced (allow) | Coordinator sends ADD_SHELTER ("Brisbane Showgrounds", capacity 400) | Shelter saved; SHELTER audit entry written | "Shelter saved", shelter count increased to 3 - PASS |
| I10 | Audit trail (non-repudiation) | Actions from tests I6 - I9 | Every action recorded with timestamp, category, and acting username | 6 audit entries present - PASS |
| I11 | Multiple simultaneous clients | GUI client and a second client connected together | Server serves both on separate threads | Both connections served concurrently - PASS |

## 3. Manual GUI tests

| ID | Test | Input data | Expected result | Actual result |
|----|------|------------|-----------------|---------------|
| G1 | Client connects to server | Start run-server.bat then run-client.bat | Login window appears; server logs "Client connected" | As expected - PASS |
| G2 | Invalid login | username "admin", password "wrong" | "Invalid credentials" message, stays on login screen | As expected - PASS |
| G3 | Valid login and tab loading | admin / admin123 | Main window with 7 tabs (Dashboard, Report Disaster, Manage Reports, Departments, Shelters, Resources, Audit Log) | As expected - PASS |
| G4 | Dashboard data from database | Open Dashboard tab | Stat cards, prioritised table, and charts populated from MySQL data | As expected - PASS |
| G5 | Shelter occupancy update | Select shelter, set occupancy to capacity, Update Occupancy | Occupancy saved; status changes to Full automatically | As expected - PASS |
| G6 | Resource request workflow | New request (DR-1001, Food Supplies, qty 10), then Approve, then Mark Delivered | Status moves REQUESTED -> APPROVED -> DELIVERED and persists in the database | As expected - PASS |
| G7 | Audit log view and filter | Open Audit Log tab, filter by SHELTER | Only shelter-related entries shown, each with timestamp and username | As expected - PASS |
