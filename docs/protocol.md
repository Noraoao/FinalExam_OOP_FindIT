# FindIT — Shared TCP Communication Protocol Specification

This document defines the communication contract between **Member A (Client)** and **Member B (Server)**.
Neither member should change `Protocol.java` without agreeing on the update and keeping this document in sync.

---

## 1. Transport & Framing Rules

| Property | Value |
| --- | --- |
| Transport | TCP (`java.net.ServerSocket` / `java.net.Socket`) |
| Default Host | `localhost` |
| Default Port | `5050` |
| Character Encoding | `UTF-8` (`StandardCharsets.UTF_8`) |
| Message Framing | **Newline-delimited** (`\n` via `PrintWriter.println` and `BufferedReader.readLine`) |
| Field Delimiter | Pipe character `|` |

### Field Escaping Rules
Because each message is one line separated by `|`, `Protocol.escapeField` / `Protocol.unescapeField` escapes special characters in every field:
- `\` → `\\`
- `|` → `\p`
- `\n` → `\n` (literal backslash + `n`)
- `\r` → removed

---

## 2. Architecture Flow

```text
Swing GUI (Client) -> FindItClientService -> TcpClient (Socket)
                                                   |
                                         TCP (UTF-8, port 5050)
                                                   |
                                                   v
SQLite Database (data/findit.db) <- DAO Layer <- Service Layer <- ClientHandler (Thread) <- ServerMain
```

- Only the **Server** accesses SQLite.
- Passwords are hashed on the server using **PBKDF2WithHmacSHA256** (`salt:hash`) and are **never** sent back to the client.

---

## 3. Supported Commands & Responses

### 3.1 Handshake (`HELLO`)
- **Request:** `HELLO`
- **Success:** `WELCOME`

### 3.2 User Registration (`REGISTER`)
- **Request:** `REGISTER|<name>|<email>|<password>`
- **Success:** `OK|<userId>|<name>|<email>|<createdAt>`
- **Error Examples:**
  - `ERROR|Name must be between 2 and 80 characters.`
  - `ERROR|Please enter a valid email address.`
  - `ERROR|Password must be at least 6 characters.`
  - `ERROR|An account with this email already exists.`

### 3.3 User Login (`LOGIN`)
- **Request:** `LOGIN|<email>|<password>`
- **Success:** `OK|<userId>|<name>|<email>|<createdAt>`
- **Notes:** Associates the authenticated `User` with the active `ClientHandler` connection.
- **Error Examples:**
  - `ERROR|Invalid email or password.`

### 3.4 Report Lost Item (`REPORT_LOST`) *(Requires Login)*
- **Request:** `REPORT_LOST|<itemName>|<description>|<category>|<location>|<date>`
- **Date Format:** `YYYY-MM-DD` (e.g., `2026-12-14`)
- **Success:** `OK|<itemId>|LOST`
- **Error Examples:**
  - `ERROR|Authentication required. Please log in first.`
  - `ERROR|Date must use YYYY-MM-DD format (e.g. 2026-12-14).`

### 3.5 Report Found Item (`REPORT_FOUND`) *(Requires Login)*
- **Request:** `REPORT_FOUND|<itemName>|<description>|<category>|<location>|<date>`
- **Success:** `OK|<itemId>|FOUND`

### 3.6 Get Items Feed (`GET_ITEMS`) *(Requires Login)*
- **Request:** `GET_ITEMS|<statusFilter>` (`ALL`, `LOST`, or `FOUND`; defaults to `ALL` if omitted)
- **Success:** `OK|<count>|<item1_fields...>|<item2_fields...>...`
  Each item consists of 10 fields in order:
  1. `id`
  2. `userId`
  3. `reporterName`
  4. `itemName`
  5. `description`
  6. `category`
  7. `location`
  8. `dateLostOrFound`
  9. `status` (`LOST` or `FOUND`)
  10. `createdAt`

### 3.7 Search Items (`SEARCH_ITEMS`) *(Requires Login)*
- **Request:** `SEARCH_ITEMS|<keyword>|<statusFilter>` (`ALL`, `LOST`, or `FOUND`)
- **Behavior:** Performs case-insensitive matching across `item_name`, `description`, `category`, `location`, and `reporterName`.
- **Success:** Same `OK|<count>|<item_fields...>` format as `GET_ITEMS`.

### 3.8 Logout (`LOGOUT`)
- **Request:** `LOGOUT`
- **Success:** `OK|Logged out`
- **Behavior:** Clears the authenticated user on the current connection.

---

## 4. Error & Disconnection Handling

- **Invalid Command / Arguments:** Server responds with `ERROR|<reason>` without closing the socket.
- **Server Down / Unreachable:** Client catches `IOException` inside `TcpClient`, closes the broken socket, and shows a Swing `JOptionPane` error without freezing the UI (`SwingWorker`).
- **Unexpected Server Disconnect:** `reader.readLine()` returns `null`; `TcpClient` throws `IOException("Server closed the connection unexpectedly.")` and the Dashboard returns cleanly to the Login view.
- **Client Disconnect:** `ClientHandler` catches `IOException` / EOF (`null`), clears session state, closes that client's socket, and exits only that thread.

---

## 5. Two-Person Ownership Rules

| Package / Path | Owner | Rules |
| --- | --- | --- |
| `com.findit.common.*` | **Shared (Member A & Member B)** | Shared models (`User`, `ItemReport`) and `Protocol.java`. Never modify independently. |
| `com.findit.client.*` | **Member A (Frontend)** | `TcpClient`, `FindItClientService`, and Swing GUI (`com.findit.client.ui`). |
| `com.findit.server.*` | **Member B (Backend)** | `ServerMain`, `ClientHandler`, SQLite DAOs (`db/`), and `service/` validation/business logic. |
| `docs/protocol.md` | **Shared (Member A & Member B)** | Canonical protocol specification. |
