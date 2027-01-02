# Zalith Launcher — Super-Optimized Community Fork

A community-maintained fork of **Zalith Launcher 2**, an Android launcher for **Minecraft: Java Edition**. This fork aims to deliver a **super-optimized launcher experience** alongside animated themes, a dark Liquid Glass interface, and practical customization.

> **Unofficial project:** This repository is not the official Zalith Launcher 2 project and is not affiliated with or endorsed by its original maintainers. The original project and its contributors retain their respective copyrights.

## Super-Optimized Experience

This fork is focused on keeping the launcher responsive while improving its appearance and customization. The goal is a streamlined interface with carefully scoped visual effects rather than unnecessary visual overhead.

Optimization is an ongoing effort. Actual performance depends on the Android device, system version, graphics drivers, launcher configuration, and the Minecraft instance being run. No specific FPS increase or performance improvement is guaranteed.

## Highlights

### Animated themes

Choose from a collection of themed colour palettes and animated scene effects:

- **Embermire** — glowing embers and volcanic warmth.
- **Crimson** — a dramatic red atmosphere.
- **Velvet Rose** — soft rose-inspired accents and drifting petals.
- **Mistwave** — cool water-inspired colours and motion.
- **Glacier** — icy tones and aurora-inspired effects.
- **Verdantfield** — natural greens and ambient particles.
- **Verdant Dawn** — warm sunrise colours.
- **Urban Ash** — a cool, urban-inspired palette.
- **Aurora** — northern-lights-inspired colour and motion.
- **Midnight** — deep night colours and celestial accents.
- **Amethyst** — rich violet and crystal-inspired colours.
- **Dynamic** — a palette derived from the device theme, where supported.
- **Custom** — create a palette using your own colour.

The available effects depend on the selected theme and the current implementation. Animation can add ambient movement such as drifting particles, glowing details, or scene-specific motion.

### Dark Liquid Glass

The launcher includes an optional **Liquid Glass** setting.

When enabled, supported Material surfaces use dark, translucent styling with rounded edges and subtle outlines. When disabled, the launcher returns to its regular colour scheme.

Some screens and custom components may use their own surface styling, so the appearance may not be identical everywhere.

## Screenshots

Screenshots and feature previews can be added here as the interface evolves.

## Building

### Requirements

- Android Studio (a recent stable version is recommended)
- Android SDK
- JDK version required by the project's Gradle configuration

### Clone the repository

```bash
git clone https://github.com/josejrexamen11-cloud/ZalithFORKED-.git
cd ZalithFORKED-
```

Open the project in Android Studio and allow Gradle to sync. Select the launcher app configuration and build or run it on a compatible Android device.

You can also build from the command line on a system with the required Android SDK and JDK configured:

```bash
./gradlew assembleDebug
```

The generated APK is normally placed under the app module's `build/outputs/apk/` directory. The exact output path can vary with the project's Gradle configuration.

## Contributing

Bug reports, focused fixes, and improvements are welcome. Before submitting a change:

1. Check whether the issue is specific to this fork or also exists upstream.
2. Keep changes scoped and preserve existing launcher functionality.
3. Test the affected screen or feature on an Android device or emulator.
4. Include clear reproduction steps and relevant build or runtime logs when reporting a problem.

## Upstream project

This fork is based on [Zalith Launcher 2](https://github.com/ZalithLauncher/ZalithLauncher2). Please refer to the upstream repository for original project information, documentation, and acknowledgements.

## License

The source code is distributed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE) for the full license text.

This fork must retain applicable upstream copyright notices and license obligations. When distributing a modified version, identify it clearly as an unofficial fork and comply with the applicable GPLv3 requirements, including any additional terms contained in the upstream license.

Third-party libraries and components remain subject to their respective licenses and notices. Refer to the source tree and bundled license files for details.
