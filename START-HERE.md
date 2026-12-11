# Start here — vitRemote full source update

1. Keep your currently working APK installed until a replacement has built and passed phone tests.
2. Use the updated source archive as the complete repository source. It keeps the original `vitRemote-main/` project folder.
3. Upload/replace the repository files in your GitHub repository, preserving the `.github/workflows/` folder.
4. In GitHub Mobile, open the repository's **Actions** tab.
5. Run **Build vitRemote APKs** with **Run workflow**. This workflow builds both debug and release APKs.
6. Wait for the workflow to finish. Download the APKs from its `vitRemote-apks` artifact.
7. Install the debug APK over the existing app only if Android accepts the signing key. If Android reports a signature conflict, stop and do not uninstall the working app until you have a backup and understand the signing difference.
8. Test the original local HTTPS/PIN controller first, then AppPilot Firebase status, each feature switch, remote Admin input, Feature 1, Feature 2, Feature 5, and Kiosk if the device is already Device Owner-authorized.

The source was statically checked, but this environment could not download Gradle 9.5.0 because `services.gradle.org` was unreachable. Therefore this archive is not a guaranteed APK build. Connection B cloud video using WebRTC/TURN is still a separate outstanding implementation.
