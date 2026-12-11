# Kiosk Protection notes

- Kiosk is separate from Feature 4's physical touchscreen shield.
- Admin can request Kiosk ON/OFF through the device's Firebase record and receives a status message.
- The request is handled by `KioskCommandActivity` using the existing `KioskProtection` helper.
- It activates only if Android already authorizes this package as Device Owner. Ordinary Device Admin or Accessibility permission is not enough.
- No Device Owner provisioning instructions or provisioning flow are included.
- The app and selected AppPilot target packages are allowlisted before Lock Task is requested.
- On Android 9+, `LOCK_TASK_FEATURE_GLOBAL_ACTIONS` is retained so the Android power/global-actions menu remains available. Home and Recents are restricted by Lock Task defaults; Back remains available.
- An in-app Emergency Release control remains available. The existing Volume Up + Volume Down recovery shortcut for Feature 4 is unchanged.
- The physical Power key is not intercepted.

The Admin status reflects the Lock Task state read by the on-device activity after the request. Verify on an already Device Owner-authorized test device before relying on Kiosk mode.
