# Booking-X

High-fidelity **Manager** UI for a shared office booking app. \
Built in Android Studio with Java Views and View Binding. \
UI-only; no server or database.

---

## Requirements

| Item | Value (from this project) |
| --- | --- |
| IDE | Android Studio (open the Gradle project root) |
| Gradle root | `BookingX/` (`rootProject.name` = `Booking-X`) |
| Package / applicationId | `com.comp2000hk.bookingx` |
| Language / UI | Java 11 (`sourceCompatibility` / `targetCompatibility`), Views + View Binding |
| minSdk | 26 |
| compileSdk / targetSdk | 37 |
| Android Gradle Plugin | 9.5.3 |

---

## Demo account

| Field | Value |
| --- | --- |
| Username | `vincent@companyx.com` |
| Password | Not checked: leave it blank or type anything. |

### Session behaviour

- After a successful sign-in, the session is stored in SharedPreferences.
- If you close and reopen the app **without logging out**, Login is skipped and Space Overview opens immediately.
- **Remember Username** only controls whether the username is pre-filled after an explicit **Log out**.
- To see the Login screen again, use the drawer → **Log out**.

### Demo day

Sample data is fixed to **21 Nov 2026 (Saturday)**. Space Overview opens on that day. “Today” in the UI means this demo date, not the device clock.

---
