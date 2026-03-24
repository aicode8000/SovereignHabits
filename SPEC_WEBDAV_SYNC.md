# SPEC_WEBDAV_SYNC.md — Nextcloud WebDAV Backup Sync (MVP)

## Goal
Add optional Nextcloud WebDAV backup sync to the Android app:
- Manual "Sync now" upload/download
- Scheduled upload (daily/weekly)
- Restore from selected backup

## Out of scope
- Real-time multi-device merge
- Server backend
- Nextcloud app/web UI

## UX
Settings -> Backup & Sync -> Nextcloud WebDAV
Fields:
- WebDAV folder URL (e.g. https://cloud.example.com/remote.php/dav/files/USER/SovereignHabits/)
- Username
- App password
- Sync mode: Manual / Daily / Weekly
- Keep last N backups (default 10)
Actions:
- Test connection
- Sync now (upload latest backup)
- List backups (remote) + Restore

## Data
Use existing local backup file format produced by app.
Remote naming: sovereignhabits-backup-YYYYMMDD-HHMM.sqlite (or same extension used by app backups).
Rotation: delete oldest remote backups beyond N.

## Security
- HTTPS only (reject http)
- No credentials in logs
- Store credentials securely (Android Keystore)
- Self-signed cert: only if user explicitly enables an "Allow self-signed" toggle (default OFF). Document risks.

## Acceptance tests
- Can upload backup to Nextcloud folder
- Can list remote backups
- Can download + restore backup
- Rotation deletes old remote backups beyond N
- Works on flaky network (retry/backoff)
