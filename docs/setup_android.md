# Setup: Android (CalDAV Tasks)

## Scope
This guide covers Story S-003, S-004, S-005, and S-006 on Android.

## Recommended Android stack
- `DAVx5` for CalDAV sync.
- `Tasks.org` as the task client.

If you already use a different CalDAV tasks client, ensure it supports VTODO tasks and reminders.

## Prereqs
- CalDAV URL from `docs/setup_pc_web.md`.
- Nextcloud app password.
- Android device with Google Play or F-Droid access.

## S-003: Install and Configure CalDAV Tasks Client

### Install apps
1. Install `DAVx5`.
2. Install `Tasks.org`.

### Add the Nextcloud account in DAVx5
1. Open `DAVx5`.
2. Tap `Add account`.
3. Choose `Login with URL and user name`.
4. Enter the CalDAV base URL from Nextcloud.
5. Enter your Nextcloud username.
6. Enter your Nextcloud app password.
7. Tap `Login`.
8. When account discovery finishes, enable Tasks sync.

### Confirm tasks appear in Tasks.org
1. Open `Tasks.org`.
2. Open the left menu.
3. Confirm you see the Nextcloud lists, including `Inbox`.
4. Create a task named `Test task - Android` in `Inbox`.

Expected results:
- Tasks are visible on Android.
- Creating a task on Android is possible.

## S-004: Configure Notifications and Reminders

1. Open `Settings` -> `Apps` -> `Tasks` (or `Tasks.org`).
2. Open `Notifications` and enable notifications.
3. In `Tasks.org`, open `Settings` -> `Notifications`.
4. Ensure default reminder behavior is enabled.
5. Create a task with a reminder 5-10 minutes ahead.

Expected results:
- Reminder notification fires at the expected time.

## S-005: Validate Bidirectional Sync

1. On PC web, create a task `Sync test - PC`.
2. Wait up to 60 seconds on Wi-Fi or 120 seconds on cellular.
3. Confirm it appears in `Tasks.org`.
4. On Android, complete the task.
5. On PC web, refresh the Tasks page and confirm the task is completed.

Expected results:
- New task appears on Android within the latency targets.
- Completion state syncs back to web.

## S-006: Configure Recurring Tasks

1. On PC web, create three tasks in `Inbox`:
2. Create `Recurring daily` and set recurrence to daily.
3. Create `Recurring weekly` and set recurrence to weekly.
4. Create `Recurring monthly` and set recurrence to monthly on a fixed day.
5. Wait for sync to Android.
6. Confirm the recurrence rules are visible in `Tasks.org`.
7. Complete each task once and confirm the next instance appears.

Expected results:
- Recurrence works on both web and Android.

## Certificate / Self-Signed Handling

If Nextcloud uses a self-signed certificate:
1. Install the CA certificate on Android.
2. Go to `Settings` -> `Security` -> `Encryption & credentials` -> `Install a certificate` -> `CA certificate`.
3. Re-open `DAVx5` and re-sync.

If you cannot install the CA, switch to a publicly trusted certificate.

## Battery and Sync Frequency

1. In `Settings` -> `Battery` -> `Battery optimization`, exclude `DAVx5` and `Tasks.org`.
2. In `DAVx5` settings, confirm a reasonable sync interval or use manual sync.

## Notes
- This completes S-003, S-004, S-005, and S-006 for Android.
- For problems, see `docs/troubleshooting.md`.
