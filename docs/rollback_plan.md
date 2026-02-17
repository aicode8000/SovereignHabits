# Rollback Plan: Nextcloud Tasks + CalDAV

## Purpose
Provide a safe rollback if the Nextcloud Tasks + CalDAV setup fails or causes data loss.

## Rollback Triggers
- Repeated sync failures across devices for more than 24 hours.
- Data loss verified on the server.
- Reminder failures with no workaround.

## Preconditions
- Identify the last known good state with a timestamp.
- Ensure server backup exists for Nextcloud.

## Rollback Steps

1. Freeze changes and inform users to stop adding or completing tasks.
2. Export current tasks if an export option exists in Nextcloud Tasks.
3. If export is unavailable, proceed with server backup restore.
4. Disable sync on mobile.
5. Android: in `DAVx5`, disable the account or disable Tasks sync.
6. iOS: `Settings` -> `Mail` -> `Accounts` -> select the CalDAV account -> disable `Calendars`.
7. Restore server data using the existing backup strategy.
8. Re-enable the mobile sync accounts.
9. Allow a full re-sync.
10. Validate with a test task created on web and completed on mobile.

## Communication
- Announce rollback start, expected downtime, and completion status.
- Provide a brief summary of cause and mitigation.

## Post-Rollback Checks
- Run the items for S-001 to S-006 in `docs/verification_checklist.md`.
- Check NFR-001 to NFR-004 for security, reliability, latency, and offline behavior.

## Notes
- Rollback requires a reliable server backup (NFR-009).
- If repeated rollbacks occur, pause deployment and investigate in `docs/troubleshooting.md`.
