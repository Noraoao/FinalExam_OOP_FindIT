# FinalExam_OOP_FindIT

|Name|NRP|Class|
|--|--|--|
|Naura Rizky Ameira|5025251001|IUP|
|Lina Fatima Azzahra|5025251168|IUP|

## Project Overview
FindIT is a Java client-server desktop application for reporting and finding lost items on campus. Users register and log in through a Swing GUI, post LOST or FOUND reports, and browse or search a shared feed. The client communicates with a multithreaded TCP server using a simple line-based text protocol, and the server stores all accounts and reports in a SQLite database. The project applies object-oriented design, socket programming, multithreading, and database connectivity in one working application.

## Project Features
|Feature |	Description|
| --- | --- |
|Accounts|	Register, log in, and log out with server-side validation|
|Report Lost	|Post a lost item (name, description, category, location, date)|
|Report Found	|Post a found item with the same details|
|Items Feed	|Shared feed with All / Lost / Found filters|
|Search	Case-insensitive| search across name, description, category, location, and reporter|
|Multi-client	|Many clients at once, one server thread per client|
|Persistence	|Data saved in a SQLite database|
|Secure passwords	|PBKDF2 (HmacSHA256) with a per-user salt; never sent back to the client|
|Failure awareness|	Client is told when the server goes down; server cleans up when a client disconnects|

## How To Run 
Requires Java 17+, verify version before continuing.
1. Build
``` $sources = Get-ChildItem -Path 'src' -Filter '*.java' -Recurse | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -cp 'lib/*' -d out $sources
```
 2. Start the server in Terminal 1
```
java -cp 'out;lib/*' com.findit.server.ServerMain
```
3. Start a client in Terminal 2 or more 
```
java -cp out com.findit.client.ClientMain
```

## How to Use
1. Click Register, create an account, then log in.
2. Click + Report Lost or + Report Found, fill in the form, and submit.
3. Category options: Electronics, ID / Cards, Keys, Bags / Wallets, Books / Stationery, Clothing, Accessories, Other (you can also type your own).
4. Date format: YYYY-MM-DD, for example 2026-12-14.
5. Browse with All Items / Lost Items / Found Items.
6. Type a keyword in Search Items and click Search.
7. Click Refresh to load the newest reports, and Logout when done.

## Project Structure 
```
FindIT/
├── src/com/findit/
│   ├── client/                    # Frontend & client networking
│   │   ├── ClientMain.java
│   │   ├── net/TcpClient.java
│   │   ├── service/FindItClientService.java
│   │   └── ui/                    # Login, Register, Dashboard, MainFrame, ReportItemDialog, UiTheme
│   ├── server/                    # Backend & server
│   │   ├── ServerMain.java
│   │   ├── net/ClientHandler.java
│   │   ├── service/               # AuthService, ItemService, PasswordHasher
│   │   └── db/                    # DatabaseManager, UserDao, ItemDao
│   └── common/                    # Shared by client and server
│       ├── model/                 # User, ItemReport
│       └── protocol/Protocol.java
├── lib/                           # sqlite-jdbc, slf4j-api, slf4j-nop
├── docs/protocol.md               # Full protocol specification
├── test/FindItIntegrationTest.java
└── README.md
```
