# ASTRA Launcher

A landscape-first Android launcher project focused on making Minecraft Java Edition more approachable on low-memory Android devices.

## Current status

**Early UI prototype (v0.1.0).** The repository now contains an Android/Kotlin/Jetpack Compose app shell, a landscape dashboard, and a GitHub Actions debug-APK workflow.

The current Play button and Content Hub are visual placeholders. Minecraft runtime launching, account authentication, downloads, mod installation, and Modrinth/CurseForge integrations are **not connected yet**.

## Design goals

- Landscape-first interface with a dark violet ASTRA theme.
- Clear navigation for Home, Play, Versions, Mods, Modpacks, and Settings.
- Performance profiles designed for devices with 3–6 GB RAM.
- Future Modrinth and CurseForge browsing, subject to each platform's API, licensing, and download requirements.
- Small, readable UI and conservative background work for low-end phones.

## Build

The GitHub Actions workflow builds a debug APK on pushes to `main` and on pull requests. You can also start it manually from the Actions tab using **ASTRA Android Build**.

## Planned milestones

1. Stabilize the Android shell and landscape UI.
2. Add device capability detection and safe RAM presets.
3. Integrate a supported Minecraft Java runtime/launcher foundation.
4. Add version and loader management.
5. Add Modrinth integration, then evaluate CurseForge API access and requirements.
6. Add modpack/resource-pack management and download progress.
7. Test on real 3 GB, 4 GB, 5 GB, and 6 GB Android devices.

## Important

RAM values are recommendations, not guarantees. The launcher must leave memory for Android and other system processes; the best allocation depends on the device, Minecraft version, mods, and available memory.
