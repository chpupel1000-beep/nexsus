# NEXUS Client — Minecraft Java 1.21.4 / Fabric

Client-side visual and quality-of-life mod with a dark purple NEXUS ClickGUI.

## Controls
- Right Shift — open/close ClickGUI
- C — hold to zoom (toggleable in Visuals)
- HUD modules — FPS, coordinates, armor, keystrokes, and clock
- Fullbright — local gamma setting

## Build a JAR with GitHub Actions
1. Create a GitHub repository named `NEXUS-CLIENT`.
2. Extract this ZIP and upload the **contents** of the `NEXUS-Client` folder to the repository root (so `build.gradle` and `.github` are at the root).
3. Commit the files to the `main` branch.
4. Open the repository's **Actions** tab and select **Build NEXUS Client**.
5. If it did not start automatically, click **Run workflow**.
6. When the run finishes successfully, open it and download the artifact **NEXUS-Client-1.21.4**. The `.jar` is inside.
7. Put the `.jar` in `.minecraft/mods` alongside Fabric API for Minecraft 1.21.4.

Requires Minecraft Java Edition 1.21.4, Fabric Loader 0.16+, Fabric API, and Java 21.

This ZIP contains source code, not a precompiled JAR. The GitHub Actions build must complete successfully before the JAR is ready to install.
