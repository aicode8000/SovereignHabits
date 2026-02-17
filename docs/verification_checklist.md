# Verification Checklist

Use this to validate Stories S-001..S-008 and NFRs. Mark each item Pass/Fail with a timestamp.

## S-001: Web Tasks Enabled
- Tasks visible in Nextcloud app menu.
- Create, edit, delete a task.
- `Inbox` list exists.

## S-002: CalDAV URL and Auth
- CalDAV URL located in `Settings` -> `Sync clients`.
- App password created in `Settings` -> `Security` -> `Devices & sessions`.
- PROPFIND returns HTTP 207:

```bash
curl -i -u 'USERNAME:APP_PASSWORD' -X PROPFIND \
  -H 'Depth: 0' \
  'https://YOUR_SERVER/remote.php/dav/'
```

## S-003: Mobile Client Connected
- Android: DAVx5 account added and Tasks sync enabled.
- Android: Tasks visible in Tasks.org.
- iOS: CalDAV account added in `Settings` -> `Mail` -> `Accounts` -> `Add Account` -> `Other` -> `Add CalDAV Account`.
- iOS: Tasks visible in `Reminders` lists.

## S-004: Reminders and Notifications
- Android: notifications enabled for Tasks app.
- iOS: notifications enabled for Reminders.
- Reminder test fires at expected time on mobile.

## S-005: Bidirectional Sync
- Create on PC -> visible on mobile within 60s (Wi-Fi) or 120s (cellular).
- Complete on mobile -> reflected on PC after refresh.
- Repeat for 5 cycles without errors.

## S-006: Recurrence
- Daily recurring task regenerates.
- Weekly recurring task regenerates on the correct day.
- Monthly recurring task regenerates on the correct date.

## S-007: Standard Lists
- Lists created: `Inbox`, `Admin`, `Sante`, `Business`.
- Basic triage rule agreed (e.g., new tasks go to Inbox).

## S-008: Onboarding + Troubleshooting
- Setup docs exist for PC web, Android, iOS.
- Troubleshooting doc includes auth, certs, latency, duplicates, notifications.

## NFR-001: Security & Privacy
- HTTPS only; no mixed content.
- App password used for mobile clients.
- No third-party analytics in task apps without consent.

## NFR-002: Sync Reliability
- 20 operations: no duplicate tasks.
- Sync success rate >= 99% for a week of normal use.

## NFR-003: Performance
- Web `Inbox` opens in <= 2s on home network.
- Mobile sync latency within targets.

## NFR-004: Availability
- Mobile client can view tasks while offline.
- Updates sync automatically after reconnect.

## NFR-005: Time-to-Capture
- Mobile task capture (title + list) <= 10s.
- Task with due date + reminder <= 20s.

## NFR-006: Notifications
- 10 reminder tests fire on time.
- Supports absolute time and relative reminders.

## NFR-007: Interoperability
- Tasks stored as CalDAV VTODO.
- Export possible from Nextcloud (or server backup).

## NFR-008: Supportability
- Troubleshooting and onboarding docs available.
- Minimal sync event logs available in client or server.

## NFR-009: Backup & Restore
- Nextcloud included in server backup.
- Restore test documented and validated.

## NFR-010: Compliance
- Credentials not stored in plain text.
- Minimal permissions on mobile apps.
- List naming policy documented.

## Evidence to attach
- Nextcloud web: app menu showing `Tasks`.
- Nextcloud web: `Tasks` list sidebar showing `Inbox`, `Admin`, `Sante`, `Business`.
- Nextcloud web: task detail view showing due date, reminder, and recurrence.
- Nextcloud web: `Settings` -> `Sync clients` showing CalDAV URL.
- Nextcloud web: `Settings` -> `Security` -> `Devices & sessions` showing app password entry.
- Android: `DAVx5` account screen showing Tasks sync enabled.
- Android: `Tasks.org` list view showing Nextcloud lists.
- Android: system `Settings` -> `Apps` -> `Tasks.org` -> `Notifications` enabled.
- iOS: `Settings` -> `Mail` -> `Accounts` -> CalDAV account details.
- iOS: `Reminders` list view showing Nextcloud lists.
- iOS: `Settings` -> `Notifications` -> `Reminders` enabled.
