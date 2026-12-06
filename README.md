# F3 Addon

A client-side Fabric mod for Minecraft **1.21.11**.

## Features

- When the F3 debug overlay is open, replace the vanilla information with only:
  - `XYZ: x y z`
  - `Facing: North / West / South / East`
- Default toggle key: **O** (`Toggle F3 Addon`).
- Mod Menu configuration screen with an ON/OFF button.

## Build

Requires Java 21 and Gradle.

```bash
gradle build
```

The distributable JAR will be in `build/libs/`.

## Notes

The mod is client-side only. Mod Menu is optional at runtime and is used to show the configuration button.
