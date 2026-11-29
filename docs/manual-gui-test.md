# CampusCare — manual GUI test task

Use this checklist in the running app. Mark **Pass/Fail** for each row and note any deviation.

Launch from VS Code terminal:

```powershell
.\mvnw.cmd exec:java
```

Before starting: **Settings → Reset demo data → Yes** so the database is in a known state.

## Known seeded state

- INC-1001 — Laboratory Computer Malfunction, High, In Progress
- INC-1002 — Wi-Fi Connectivity Issue, Medium, Reported
- INC-1003 — Classroom Projector Failure, Low, Resolved
- Subscribers: Laboratory Technician, IT Support Staff, Department Coordinator — all subscribed to INC-1001

## Checklist

| # | Screen | Action | Expected result | Pass/Fail |
| --- | --- | --- | --- | --- |
| 1 | Overview | Open the app | Window opens; Overview is the active lime nav pill; three stat cards show 3 total incidents | |
| 2 | Overview | Click **View urgent incidents** | Incidents screen opens with the High-priority filter applied | |
| 3 | Incidents | Type `Wi-Fi` in search | Only INC-1002 remains in the table | |
| 4 | Incidents | Type `50%` in search | No crash; no rows unless a title contains that text | |
| 5 | Incidents | Set category, priority and status filters to non-`All` values | Table narrows to rows matching all three filters | |
| 6 | Incidents | Select INC-1002 → **Edit** → change location → **Save changes** | Dialog closes; table shows the new location | |
| 7 | Incidents | Click **Export CSV** | `incidents.csv` appears in the project folder with a header and three rows | |
| 8 | Create Incident | Click **Create Incident**, leave all fields blank, click submit | Validation dialog lists title, location, description and category errors; no row is inserted | |
| 9 | Create Incident | Enter title `Test Lab PC`, description, location `Lab 1`, category `Laboratory Equipment`, priority `High`, reported by `Tester`, method **Email**, submit | Console prints an `[Email]` block; details screen opens for the new INC-1004 | |
| 10 | Details | Confirm subscriber rows and status buttons | All three observers listed; **Mark as In Progress** enabled, **Mark as Resolved** disabled | |
| 11 | Details | Click **Mark as In Progress** | Console prints three observer updates; status badge changes; notification history gains three rows | |
| 12 | Details | Click **Unsubscribe** on Laboratory Technician, then **Mark as Resolved** | Only IT Support Staff and Department Coordinator receive updates; Lab Tech is silent | |
| 13 | Details | Try to mark the same incident In Progress again | Button is disabled; status cannot go backwards or repeat | |
| 14 | Subscribers | Add subscriber `Tester`, role `Campus Security`, then **Remove** it after confirming | Row appears, then disappears; confirmation dialogs behave as expected | |
| 15 | Subscribers | Select INC-1004 and a subscriber, click **Subscribe** then **Unsubscribe** | Subscription state changes and persists after switching screens | |
| 16 | Observer Demo | Select INC-1004, click **Simulate update** | Feed lists exactly the currently subscribed observers; subscriber cards show delivery methods | |
| 17 | Observer Demo | Click **Reset feed** | Feed clears; incident status and subscriptions are unchanged | |
| 18 | Notifications | Search by recipient, then filter method = `Email` | Only matching rows appear | |
| 19 | Notifications | Filter status = `SMS` method | Only SMS rows appear; no crash with empty results | |
| 20 | Notifications | Click **Mark all as read** | Every row's Read column becomes `Yes`; Settings unread count becomes 0 | |
| 21 | Settings | Check counts and database path | Counts match the tables; path shows `campuscare.db` | |
| 22 | Settings | **Reset demo data → Yes** | Three sample incidents and three subscribers return; notification history is cleared | |
| 23 | Persistence | Close the app, relaunch | Edited/created data from steps 6 and 9 is still present; seeding does not duplicate rows | |

## Failure notes

Record for any failure: screen, exact action, expected result, actual result.
