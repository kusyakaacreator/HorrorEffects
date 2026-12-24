# HorrorEffects — Minecraft 1.20.1 Forge

A first complete implementation of the multiplayer horror cutscene described for this project.

## Implemented scene

The command is:

```text
/horroreffect nightmare start
```

The command requires permission level 2 (operator / cheats). The player who runs it is excluded. Every other online player receives an individual scene and an NPC that is visible only to that player:

1. A vignette gradually darkens the edges of the screen.
2. The camera pulls back from the player.
3. The camera approaches the NPC in front of the player.
4. The NPC begins twitching abruptly.
5. A black spherical anomaly grows around and covers the NPC.
6. The NPC disappears while the anomaly shrinks away.
7. The camera returns to the player's original view.

The sequence lasts about 12.5 seconds. The NPC uses the standard wide player model and Minecraft's default Steve skin. The entity is not shared with the command initiator or other viewers.

The effect name is currently a label for the scene (`nightmare`, `intro`, or any other single word); the first version plays the same cutscene for any supplied name.

## Install and test

Both the client and the server must run Forge 1.20.1 and have this mod installed. All players who can receive the scene need the mod on their client.

1. Build the project using JDK 17. The included `gradlew` / `gradlew.bat` scripts download Gradle 8.8 on first run, so a separate Gradle installation is not required.
2. Run `./gradlew build` (Windows: `gradlew.bat build`, or double-click `build.bat`).
3. Put `build/libs/HorrorEffects-1.0.0.jar` into the `mods` folder on the server and each participating client.
4. Start the server and run `/horroreffect nightmare start` as an operator.

## GitHub Actions build

The included workflow `.github/workflows/build.yml` builds the mod using Java 17 and Gradle 8.8 on every push to `main`/`master`, and also supports a manual run. It uploads the resulting JAR as a workflow artifact.

## Technical notes

- Minecraft: 1.20.1
- Forge target: 47.4.32
- Java target: 17
- Mod ID: `horror_effects`
- The cutscene camera, vignette, and model animation run client-side. The NPC is spawned and removed server-side.
- A client sends a finish packet to remove its own NPC early; a server-side lifetime limit is also present as a fallback.

## Current limitation

The source project was assembled in an environment without access to Maven/Gradle dependency downloads, so this archive does not include a compiled JAR. The included Gradle bootstrap and GitHub Actions workflow are intended to produce the JAR in a Java 17 build environment. The source has not yet been verified by a real Forge compile or an in-game multiplayer test.
