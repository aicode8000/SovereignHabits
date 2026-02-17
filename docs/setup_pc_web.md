# Setup: PC Web (Nextcloud Tasks)

## Scope
This guide covers Story S-001, S-002, S-007, and a reminder for S-008 on PC web.

## Prereqs
- Nextcloud server reachable over HTTPS (TLS).
- Your Nextcloud user account.
- Admin has enabled the Tasks app (if you cannot enable apps yourself).

## S-001: Enable and Validate Tasks (Web)

1. Sign in to Nextcloud in a desktop browser.
2. Open the app menu (top-left, grid icon).
3. Click `Tasks`.
4. Verify you can see the Tasks UI.
5. Create a task named `Test task - PC` and save it.
6. Create a list named `Inbox` if it does not already exist.
7. Edit the test task to add a due date, a reminder, and a recurrence rule.
8. Delete the test task to confirm delete works.

Expected results:
- Tasks is visible in the app menu.
- Create, edit, and delete work.
- `Inbox` list exists.

## S-002: Get CalDAV URL and Auth Method

1. In Nextcloud web, click your avatar (top-right).
2. Click `Settings`.
3. In the left sidebar, click `Sync clients` (or `Mobile & desktop`, depending on version).
4. Find the **CalDAV** section and copy the CalDAV URL.

Common CalDAV endpoints (do not assume; prefer the UI):
- `https://YOUR_SERVER/remote.php/dav/`
- `https://YOUR_SERVER/remote.php/dav/calendars/USERNAME/`

### App password (recommended)
1. In Nextcloud web, click your avatar (top-right).
2. Click `Settings`.
3. In the left sidebar, open `Security`.
4. Under `Devices & sessions`, create an app password for your mobile client.
5. Store it in your password manager. Do not reuse your main password.

## Quick Validation (Optional)
Use a terminal to confirm TLS and basic auth work.

1. Check the TLS certificate chain:

```bash
openssl s_client -connect YOUR_SERVER:443 -servername YOUR_SERVER < /dev/null
```

2. Make a CalDAV PROPFIND (will return XML; 207 is expected):

```bash
curl -i -u 'USERNAME:APP_PASSWORD' -X PROPFIND \
  -H 'Depth: 0' \
  'https://YOUR_SERVER/remote.php/dav/'
```

If you use a self-signed cert, see `docs/troubleshooting.md` for trust steps.

## S-007: Standard Lists and Triage Rules

1. In the left sidebar, click `Add list` (or `+` next to Lists).
2. Create list `Inbox`.
3. Create list `Admin`.
4. Create list `Sante`.
5. Create list `Business`.
6. Set the default capture rule: all new tasks go into `Inbox` first.
7. During daily review, move tasks to `Admin`, `Sante`, or `Business`.

Expected results:
- All four lists exist.
- A simple triage rule is agreed and documented.

## S-008: Onboarding Reminder
Use the Android and iOS setup docs to complete mobile onboarding, then validate sync and reminders using the verification checklist.

## Notes
- This completes S-001, S-002, and S-007 on PC.
- Keep the CalDAV URL and app password handy for mobile setup.

## 15-minute onboarding

Use this timeboxed flow to complete first-time setup.

0-3 minutes
1. Complete `docs/setup_pc_web.md` sections S-001 and S-002.
2. Copy the CalDAV URL and create an app password.

3-7 minutes
1. On Android, follow `docs/setup_android.md` S-003.
2. On iOS, follow `docs/setup_ios.md` S-003.

7-12 minutes
1. Configure reminders on mobile using `docs/setup_android.md` S-004 and `docs/setup_ios.md` S-004.
2. Run a quick bidirectional sync test from `docs/setup_android.md` S-005 or `docs/setup_ios.md` S-005.

12-15 minutes
1. Create standard lists using S-007 in this file.
2. Record the first sync results in `docs/test_journal_template.md`.
3. Check key items in `docs/verification_checklist.md`.
