# Verity — Fabric Mod for Minecraft 1.21.11

A fan-made take on the viral "Verity" horror concept (ThatMob's ARG): a
small friendly floating companion that talks to you in chat, then slowly
corrupts over a few in-game days until it becomes hostile and hunts you.

This is **source code only** — see "Why isn't there a .jar?" below.

## What it does

- Spawn Verity with the **Verity Box** item (right-click a block to place it).
- Talk to it by typing `verity <your message>` in chat. It replies using a
  fully offline, keyword-based dialogue system — no API keys, no internet
  connection required for players.
- Verity has 3 stages, driven purely by how long it's been alive:
  - **Friendly** (0–2 in-game days): follows you around, chats normally.
  - **Unsettled** (2–5 in-game days): ominous one-liners, ambient sounds.
  - **Hostile** (5+ in-game days): stops being nice, actively hunts and
    attacks the nearest player.
- Tune the timings in `VerityEntity.java` (`UNSETTLED_AFTER_TICKS`,
  `HOSTILE_AFTER_TICKS`).

## Project layout

```
src/main/java/com/verity/mod/         common code (entity, item, dialogue, mod init)
src/main/resources/                   fabric.mod.json, lang, textures, models
src/client/java/com/verity/mod/client/  render-only code (model, renderer, client init)
```

## How to build a .jar

You'll need, on your own machine (this was written in an environment
without access to Minecraft/Fabric's servers, so it could not be
compiled here):

1. **JDK 21** (e.g. Temurin 21).
2. **An IDE with Fabric support** — IntelliJ IDEA is the easiest path:
   - Install the "Minecraft Development" plugin (optional but helpful).
   - Open this folder as a Gradle project (`File > Open`, pick the folder
     with `build.gradle`).
   - IntelliJ will offer to generate the Gradle wrapper / import the
     project. Let it run `gradle` and download dependencies — this step
     needs an internet connection since it fetches Minecraft, Yarn
     mappings, and Fabric API from Mojang/Fabric's servers.
3. Once the project has synced, run the Gradle task **`build`**
   (Gradle panel → Tasks → build → `build`), or from a terminal in the
   project folder:
   ```
   gradle build
   ```
   (If you don't have Gradle installed, run `gradle wrapper` once first,
   or just let IntelliJ's bundled Gradle handle it.)
4. Your mod jar will appear at `build/libs/verity-1.0.0.jar`. Drop that
   into your `.minecraft/mods` folder alongside **Fabric API** and
   **Fabric Loader 0.18.2+** for Minecraft 1.21.11.

## Things worth double-checking before/while building

Minecraft 1.21.11 was a fast-moving, very recent version at the time
this was written (it's the last version to support Yarn mappings before
Fabric moves to Mojang's official mappings). A few spots to check if the
build complains:

- **`gradle.properties`** — `yarn_mappings` and `fabric_version` are
  filled in with best-known values; confirm the exact build strings at
  <https://fabricmc.net/develop/> and the
  [Fabric API releases page](https://github.com/FabricMC/fabric-api/releases)
  and update them if Gradle can't resolve them.
- **Render pipeline** (`src/client/.../VerityEntityRenderer.java`,
  `VerityRenderState.java`, `VerityEntityModel.java`) — Minecraft 1.21.x
  renders entities through an immutable "render state" object rather
  than touching the entity directly on the render thread. The code here
  follows that pattern, but if the exact method signatures shifted in
  1.21.11 your IDE will flag it immediately with a red underline — it's
  normally a one-line fix (e.g. a renamed method).
- **Item model format** — Minecraft's item model system changed around
  1.21.4 (new `assets/verity/items/verity_box.json` "item asset"
  definition alongside the classic `models/item/verity_box.json`). Both
  are included; if the item renders as a missing-texture purple/black
  cube, that's the first place to check.

None of this changes the actual mod design — it's all normal "which
exact method name does this Minecraft version use" friction that comes
with modding a version this new, and your IDE will point you straight
at any mismatches.

## Extending it

- Want Verity to be powered by a real LLM instead of canned lines (like
  the fan-made "Verity JE" mod uses Groq)? Swap the body of
  `VerityDialogue.respond(...)` for an HTTP call using
  `java.net.http.HttpClient` and your own API key. Keep it server-side
  only, and never hardcode a secret key into the mod you distribute.
- Want a nicer-looking Verity than a plain cube? Replace
  `VerityEntityModel` with a model exported from Blockbench (Minecraft
  Bedrock/Java entity format) — the renderer code doesn't need to change.
