# Setup: iOS (CalDAV Tasks)

## Scope
This guide covers Story S-003, S-004, S-005, and S-006 on iOS.

## Recommended iOS stack
- Built-in `Reminders` app with a CalDAV account.

If you use a third-party CalDAV tasks app, ensure it supports VTODO tasks and reminders.

## Prereqs
- CalDAV URL from `docs/setup_pc_web.md`.
- Nextcloud app password.
- iOS device with access to Settings.

## S-003: Add CalDAV Account

1. Open `Settings`.
2. Go to `Apps` -> `Mail` -> `Accounts` -> `Add Account`.
3. Tap `Other`.
4. Under `Calendars`, tap `Add CalDAV Account`.
5. Enter the server hostname only, not the full URL.
6. Enter your Nextcloud username.
7. Enter your Nextcloud app password.
8. Set Description to `Nextcloud Tasks`.
9. Tap `Next` and wait for verification.
10. Ensure `Calendars` is enabled for this account.

Note: Some iOS versions label this differently. Use the Settings search bar if needed.

## S-003: Confirm Tasks in Reminders

1. Open the `Reminders` app.
2. Tap `Lists`.
3. Confirm you see the Nextcloud lists, including `Inbox`.
4. Create a task named `Test task - iOS` in `Inbox`.

Expected results:
- Tasks are visible on iOS.
- Creating a task is possible.

## S-004: Configure Notifications and Reminders

1. Open `Settings` -> `Notifications`.
2. Select `Reminders`.
3. Enable `Allow Notifications` and choose your preferred alert style.
4. In `Reminders`, create a task with a reminder 5-10 minutes ahead.

Expected results:
- Reminder notification fires at the expected time.

## S-005: Validate Bidirectional Sync

1. On PC web, create a task `Sync test - PC`.
2. Wait up to 60 seconds on Wi-Fi or 120 seconds on cellular.
3. Confirm it appears in `Reminders`.
4. On iOS, complete the task.
5. On PC web, refresh the Tasks page and confirm the task is completed.

Expected results:
- New task appears on iOS within the latency targets.
- Completion state syncs back to web.

## S-006: Configure Recurring Tasks

1. On PC web, create three tasks in `Inbox`.
2. Create `Recurring daily` and set recurrence to daily.
3. Create `Recurring weekly` and set recurrence to weekly.
4. Create `Recurring monthly` and set recurrence to monthly on a fixed day.
5. Wait for sync to iOS.
6. In `Reminders`, open each task and confirm recurrence settings.
7. Complete each task once and confirm the next instance appears.

Expected results:
- Recurrence works on both web and iOS.

## Certificate / Self-Signed Handling

If Nextcloud uses a self-signed certificate:
1. Install the CA certificate profile on iOS.
2. Go to `Settings` -> `General` -> `VPN & Device Management` and trust the profile.
3. Go to `Settings` -> `General` -> `About` -> `Certificate Trust Settings` and enable full trust for the CA.
4. Re-open `Reminders` and allow it to sync.

If you cannot install the CA, switch to a publicly trusted certificate.

## Notes
- This completes S-003, S-004, S-005, and S-006 for iOS.
- For problems, see `docs/troubleshooting.md`.
