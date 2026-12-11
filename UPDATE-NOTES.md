# vitRemote AppPilot update — 11 December 2026

See `DELIVERY-STATUS.txt` for exact implementation and verification boundaries and `USER-TEST-NOTES-2026-12-11.md` for the supplied test evidence.

## Main fixes

1. MediaProjection VirtualDisplay lifecycle: keep the display for the life of one user-approved capture session; resize and replace its Surface instead of creating another VirtualDisplay on the same projection token.
2. H.264 failure recovery: fall back to MediaProjection + ImageReader JPEG frames when encoder creation/start fails.
3. Device identity and heartbeat: deterministic Android ID-derived device key and strict recent-heartbeat online display.
4. New Admin remote input controls via Firebase with callback-based gesture results, including operation while Feature 4's shield is active.
5. Typed multi-command sequences with per-command result waiting.
6. Five feature target selectors and ON/OFF flags; Feature 5 accessible form detection and explicit reviewed bulk fill.
7. Admin Kiosk request/status, gated by Device Owner authorization.
8. Feature 1 WebView cookies and HTTP compatibility; immersive display remains in place.

## Important architecture boundary

AppPilot control commands are transported by Firebase. The live screen preview remains the original local HTTPS/PIN controller embedded in Admin. A separate view-only Connection B using WebRTC/TURN has not been implemented in this source package.

## Security

No Firebase Authentication is configured, as requested. Public unauthenticated read/write rules expose device records and command paths to anyone who can access the database. Do not use public rules for sensitive or unattended devices. A password embedded in the Admin HTML would not secure Firebase.
