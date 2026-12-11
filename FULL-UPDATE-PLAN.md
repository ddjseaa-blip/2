# vitRemote + AppPilot — Full Update and Upgrade Plan

This plan is based on the December 10 source ZIP and the December 11 `ssks.txt` plus eight supplied screenshots. The status labels below distinguish code changes from work that still requires a build or real device.

## 1. Original vitRemote remote control

- Preserve the original local HTTPS + PIN controller.
- Preserve the original controller's live preview, pointer/touch gestures, swipe, scroll, text input, and navigation actions.
- Repair MediaProjection stream startup and avoid creating more than one VirtualDisplay per user-approved projection session.
- Recover to JPEG capture if H.264 encoder startup fails.
- Keep Full Screen and Compact Preview.
- Verify on Android 10 and Android 15 before replacing any existing APK.

**Source status:** VirtualDisplay lifecycle repair and ImageReader/JPEG fallback added. Still needs Gradle build and physical-device tests.

## 2. New Admin remote input controls

- Add remote Back, Home, Recents, tap, long press, and directional swipes.
- Carry commands through Firebase so the input channel is not dependent on the phone's local HTTPS endpoint.
- Queue gestures and wait for Android's Accessibility gesture callback before reporting success/failure.
- Temporarily release Feature 4's touch shield for the injected gesture, then restore the shield.
- Keep the live preview and input transport clearly separated.

**Source status:** Firebase remote input controls added. The Admin's live preview still uses the original local HTTPS/PIN controller. Full internet video with WebRTC/TURN and a separate view-only Connection B are still outstanding.

## 3. Device discovery and OFFLINE correction

- Use a stable Android ID-derived device key rather than a newly generated random UUID on every app installation.
- Publish a heartbeat every 20 seconds.
- Show ONLINE only when a true online flag and a recent lastSeen timestamp (under 90 seconds) are both present.
- Preserve Android version, manufacturer/model, installed apps, selected package targets, and status.
- Identify and manually remove stale legacy random-ID records if they remain in Firebase.

**Source status:** Stable key and strict heartbeat display added. Existing stale Firebase records are not automatically deleted. Real-device/offline-reconnect testing remains outstanding.

## 4. Feature 1 — Interactive website

- Own package selector and independent ON/OFF switch.
- Edit the website URL in Admin and store it per device and package in Firebase.
- Launch a real Android WebView rather than a static preview.
- Support normal links, buttons, page navigation, forms, JavaScript, cookies, and scrolling where the website allows WebView use.
- Keep browser toolbar/menu hidden using immersive mode.
- Provide loading/error/retry feedback and preserve URL overrides.

**Source status:** Existing Firebase URL override remains; feature switch, cookie support, and HTTP compatibility added. Some websites deliberately block embedded WebViews or require a supported external browser; no app can guarantee every site behaves exactly like Chrome. HTTP is unencrypted; prefer HTTPS.

## 5. Feature 2 — Typed command automation

- Own package selector and independent ON/OFF switch.
- Typed commands only; no voice requirement.
- Support OPEN app name/package, CLOSE (return Home), FIND, TAP, TYPE, WAIT, SCROLL, SWIPE, LONG PRESS, BACK, HOME, RECENTS, NOTIFICATIONS, QUICK SETTINGS, and permitted SCRAPE.
- Execute multi-line sequences in order and wait for each command result.
- Require the selected Feature 2 package to be foreground for screen-reading and UI interaction commands.
- Report command success/failure to Admin.

**Source status:** OPEN app-name matching and sequential typed command execution added. Accessibility can only interact with elements exposed by the target app; inaccessible/custom controls and protected screens may not work. SCRAPE is not OCR and remains blocked for identified financial/wallet packages.

## 6. Feature 3 — App OPEN/CLOSE

- Own package selector and independent ON/OFF switch.
- OPEN selected Feature 3 package.
- CLOSE returns to Home; Android does not allow an ordinary app to force-stop another app.
- Report results to Admin.

**Source status:** Existing behavior retained and Feature 3 switch enforced. Requires device testing.

## 7. Feature 4 — Physical Control Block

- Own package selector and independent ON/OFF switch.
- Keep the physical touchscreen shield.
- Keep remote gesture injection working while the shield is active.
- Leave Back available; block Home/Recents key events where Android/OEM navigation permits.
- Keep the local Volume Up + Volume Down emergency release.
- Do not claim that an ordinary AccessibilityService can block every system gesture or the physical power key.

**Source status:** Existing shield retained, remote gesture queue reports actual callback result, and Back filtering removed. Home/Recents filtering remains best-effort on some Android navigation modes.

## 8. Feature 5 — Smart form detection and bulk filling

- Own package selector and independent ON/OFF switch.
- Detect accessible editable fields and show labels/IDs.
- Accept a JSON object mapping labels to values.
- Require the operator to review and confirm before filling.
- Skip password/OTP/payment-related fields and password input nodes.
- Never submit a form.

**Source status:** Accessible field detection and reviewed JSON bulk fill added. Custom controls, protected WebViews, and unlabeled fields may not be accessible. Requires device testing.

## 9. Kiosk

- Separate Admin ON/OFF request and reported status.
- Lock Task Mode only when Android already authorizes the app as Device Owner.
- Restrict Home and Recents; keep Back available and the Android power/global-actions menu available.
- Keep emergency release.
- Do not add Device Owner provisioning instructions or silently provision the device.

**Source status:** Admin request/status path added, using an on-device activity and existing Lock Task helper. It will report inactive if Device Owner authorization is missing. Requires a device-owner-authorized test device to verify.

## 10. Connection B — view-only full-screen video

- Separate from Connection A and from remote input controls.
- Show the entire Android display, including Home, app switches, and transitions.
- Require explicit MediaProjection consent on the phone.
- Use WebRTC with TURN for internet video transport.
- Keep Connection B strictly view-only; no tap, swipe, or command controls inside that viewer.

**Source status:** Not implemented in this source update. Current Admin preview is still the original local HTTPS/PIN controller and is not a substitute for Connection B.

## 11. AppPilot Admin

- Device discovery, online/offline status, and last-seen time.
- Five independent package selectors and five independent feature switches.
- Feature 1 URL editor.
- Feature 2 command console, multi-line sequence runner, and result history.
- Feature 3 OPEN/CLOSE.
- Feature 4 shield controls.
- Feature 5 form detection and reviewed fill.
- Kiosk request and status.
- New Firebase remote input controls.
- Original local controller preview with compact/fullscreen options.

**Source status:** These controls are present in the updated Admin source. Connection B cloud video remains outstanding.

## 12. Build, verification, and delivery

- Run JavaScript syntax checks, JSON validation, and XML parsing.
- Build both debug and release APKs in GitHub Actions.
- Test original remote functions, Admin commands, all five feature switches, form filling, kiosk behavior, and reconnection on Android 10 and Android 15.
- Keep the currently working APK installed until the replacement build and tests pass.

**Source status:** Static JavaScript/JSON/XML checks pass. This environment could not download Gradle 9.5.0 because `services.gradle.org` could not be resolved, so no successful APK build or device test is claimed. GitHub Actions was updated to current major actions (checkout v7, setup-java v5, setup-gradle v6, upload-artifact v7).
