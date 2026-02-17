# Troubleshooting: Nextcloud Tasks + CalDAV

This guide aligns to Story S-008 and the NFRs. Use it when setup or sync fails.

## 1) Cannot find Tasks in Nextcloud web (S-001)

Symptoms:
- `Tasks` is missing from the app menu.

Checks:
- Ask admin to enable the **Tasks** app in Nextcloud.
- Confirm you are logged in to the correct server and user.

## 2) CalDAV URL not working (S-002)

Symptoms:
- Mobile client fails to discover collections.

Checks:
- Use the CalDAV URL from `Settings` -> `Sync clients` in Nextcloud web.
- Validate with terminal:

```bash
curl -i -u 'USERNAME:APP_PASSWORD' -X PROPFIND \
  -H 'Depth: 0' \
  'https://YOUR_SERVER/remote.php/dav/'
```

Expected:
- HTTP 207 with XML response.

## 3) Authentication failures (S-002, S-003)

Symptoms:
- `Invalid credentials` or repeated password prompts.

Checks:
- Use an **app password** from `Settings` -> `Security` -> `Devices & sessions`.
- Verify the username is correct (case sensitive on some servers).
- Test login in browser with the same credentials.

## 4) Self-signed certificate errors (NFR-001)

Symptoms:
- TLS errors, `certificate not trusted`, or sync blocked.

Fix:
- Install and trust the CA certificate.
- Android: `Settings` -> `Security` -> `Encryption & credentials` -> `Install a certificate` -> `CA certificate`.
- iOS: `Settings` -> `General` -> `VPN & Device Management` -> trust profile, then `About` -> `Certificate Trust Settings`.

If you cannot trust the CA:
- Use a publicly trusted certificate on your Nextcloud domain.

## 5) Sync latency or missing updates (S-005, NFR-003)

Symptoms:
- Tasks take more than 60s (Wi-Fi) or 120s (cellular) to sync.

Checks:
- Ensure mobile sync is enabled for Tasks (DAVx5 or iOS account).
- Refresh/force sync in the client.
- Check server load or maintenance windows.
- Exclude sync apps from battery optimization (Android).

## 6) Duplicates or conflicts (NFR-002)

Symptoms:
- Duplicate tasks appear or edits conflict.

Checks:
- Ensure only one CalDAV sync layer is active (avoid multiple apps syncing the same tasks).
- Confirm each device uses the same account and list.
- If conflicts appear, keep the most recent version and delete duplicates.

## 7) Reminders not firing (S-004, NFR-006)

Symptoms:
- Task reminders do not notify.

Checks:
- Confirm OS notification permissions are enabled for the task app.
- Verify the reminder time is in the future.
- Android: disable battery optimization for DAVx5 and task app.
- iOS: check Focus modes and notification summary settings.

## 8) Offline behavior unclear (NFR-004)

Symptoms:
- Tasks not available without network.

Checks:
- Confirm the client supports offline storage.
- On iOS, open `Reminders` once while online to cache lists.
- On Android, confirm DAVx5 is not blocked and sync has completed at least once.

## 9) Performance issues on web (NFR-003)

Symptoms:
- `Inbox` view loads slowly (>2s).

Checks:
- Try from a different network.
- Check server performance and database health.
- Reduce list size temporarily to isolate client-side UI issues.

## 10) Backup and restore gaps (NFR-009)

Symptoms:
- Concern about data loss.

Checks:
- Confirm Nextcloud is included in server backup (snapshot/rsync/etc.).
- Perform a small restore test if possible.

## When to escalate
- Repeatable auth errors after app password reset.
- TLS errors after CA trust is installed.
- Consistent sync failures across multiple devices.

Collect:
- Timestamp of failure.
- Device OS version.
- App version.
- Steps to reproduce.
