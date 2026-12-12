# TaCZ Armoury Gun Displays — CurseForge page

8 Dec 2026 · JamJoy. Live version: https://claude.ai/artifact/KMQgyZraTgULpvXRV2X84g

## Project fields

| Field | Value |
|---|---|
| Project name | TaCZ Armoury Gun Displays |
| Summary (short) | Hang your TaCZ guns, ammo and attachments on pegboard walls and ammo shelves, rendered with TaCZ's own 3D models. |
| Class | Mods |
| Main category | Decoration |
| Extra categories | Armor, Tools & Weapons; Addons |
| Game version | 1.21.1 (NeoForge), 1.20.1 (Forge) |
| Loader | NeoForge, Forge |
| Required dependency | Timeless and Classics Zero (TaCZ) 1.1.0+ |
| Licence | MIT |
| Logo | src/main/resources/tacz_armoury_logo.png |
| Source / issues | Link your GitHub repo if you publish one |

## Description (paste into the main description)

**TaCZ Armoury Gun Displays** adds pegboard wall panels for Timeless and Classics Zero. Hang rifles, pistols, ammo and attachments on the wall and they show up with TaCZ's own 3D gun models, so your base finally looks like an armoury instead of a row of chests.

### Features

- **Wall Display** pegboard panels in two finishes: **steel** and **tan**. Each finish has four texture variants (clean, scuffed, stained, marked with tape and a tool outline), picked at random when you place a panel, so a long wall looks lived-in instead of tiled.
- Four slots per panel:
    - a long gun across the top
    - a pistol bottom left
    - two small slots bottom right, stacked, for ammo, ammo boxes or attachments
- Panels placed side by side read as one continuous pegboard wall.
- Works with any gun pack that adds guns to TaCZ. Guns are sorted by TaCZ's own gun type.
- **Ammo Shelf**: a steel shelf unit with two shelves of three spots. Right-click TaCZ ammo or an ammo box onto a spot and it stands there with TaCZ's own model; right-click empty-handed to take it back. Hoppers can fill it (ammo only).
- **Gun Rack**: a steel floor rack that stands four rifles, shotguns or SMGs upright side by side. Crouch + right-click a gun into it. Racks in a row look like one long rack.
- Small attachments (silencers, lasers, scopes, stocks, grips) are drawn big enough to read on the board.
- Breaking a panel, shelf or rack drops everything on it.
- Cheap vanilla recipes.

### How to use

1. Craft a panel and place it on a wall. If you place it on the floor, it faces you.
2. **Crouch + right-click** the panel while holding a TaCZ gun, ammo or attachment. It goes into the slot you clicked, or the first free slot that fits it.
3. Ammo and attachments also go on with a plain right-click. Guns need the crouch, because a plain right-click with a gun aims.
4. **Right-click with an empty hand** to take out the item you clicked.
5. **Crouch + right-click with both hands empty** to open the slot menu and move things around.

### Recipes

- **Steel Wall Display ×4**: 3 iron nuggets on top, 3 planks (any wood) underneath.
- **Tan Wall Display ×4**: 3 sticks on top, 3 planks (any wood) underneath.
- **Ammo Shelf ×2**: 3 iron ingots, 2 iron nuggets in the middle row, 3 iron ingots.
- **Gun Rack ×2**: 2 iron nuggets on top (corners), nugget / stick / nugget in the middle, 3 iron ingots on the bottom.

All of them are mined with a pickaxe.

### Config

`config/tacz_armoury-client.toml`

- `renderDistance` (default 48, range 8–128): how far away guns on panels are drawn. Lower it if a big armoury costs you FPS.

Modpack makers and resource pack authors can change how each item sits on the board (and on the shelf, under "ammo_shelf") in `assets/tacz_armoury/tacz_armoury/poses.json`. Press F3+T to reload it in game.

### Requirements and compatibility

- Minecraft 1.21.1 (NeoForge) or 1.20.1 (Forge)
- **Timeless and Classics Zero (TaCZ) 1.1.0 or newer** for your version, required
- Needed on both client and server

### FAQ

**Right-clicking with a gun just aims.** Crouch first. TaCZ grabs the plain right-click for aiming.

**A gun from my gun pack sits a bit off.** Send a screenshot and the gun's name on the issues page. Poses are tuned per item type and can be adjusted.

**Can I use this in my modpack?** Yes. It's MIT licensed.

**Is there a 1.20.1 version?** Yes: a Forge 1.20.1 file is uploaded alongside the NeoForge 1.21.1 one, for TaCZ 1.1.x on Forge.

### Credits

Made by JamJoy. The pegboard textures are drawn by a small script in the source (tools/gen_pegboard.py). The logo was made with AI (Krea 2 Turbo with a 16×16 pixel-art LoRA). This mod isn't affiliated with the TaCZ team.

## File upload and screenshots

### File

`<version>` = `mod_version` in `gradle.properties` (and `forge-1.20.1/gradle.properties`; keep the two the same).

- **File (1.21.1):** `tacz-armoury/build/libs/tacz_armoury-<version>.jar` (from `.\gradlew build` in `zct\`)
- **Display name:** TaCZ Armoury Gun Displays `<version>` (NeoForge 1.21.1)
- **File (1.20.1):** `tacz-armoury/forge-1.20.1/build/libs/tacz_armoury-1.20.1-<version>.jar` (from `.\gradlew build` in `tacz-armoury\forge-1.20.1\`); game version 1.20.1, loader Forge
- **Display name:** TaCZ Armoury Gun Displays `<version>` (Forge 1.20.1)
- **Release type:** Beta
- **Game version:** 1.21.1, **Loader:** NeoForge, **Environment:** Client and Server
- **Related projects:** Timeless and Classics Zero (TaCZ) as a *Required dependency*

### Changelog for this file

> 0.4.2 (Beta): crash fix (crouch + right-click with a gun on an ordinary block), guns on the wall and the rack at the size you hold them.
>
> 0.4.1 (Beta): Gun Rack guns stand barrel up; attachments sized by type.
>
> 0.4.0 (Beta): new Gun Rack (four long guns upright), small attachments drawn 2x, and a Forge 1.20.1 version.
>
> 0.3.1, first public release (Beta):
>
> - Steel and tan pegboard Wall Displays, three texture variants each, picked at random when placed
> - Four slots: long gun, pistol and two stacked small slots for ammo, ammo boxes and attachments
> - Crouch + right-click to mount guns; empty-hand right-click to take items out; crouch + empty-hand right-click opens the slot menu
> - Guns drawn with TaCZ's own models; per-item poses in poses.json (F3+T to reload)
> - Client config for render distance
> - Cheap vanilla recipes

### Screenshots to take

Use the default TaCZ gun pack, good lighting and shaders off so the pixel textures read clearly.

1. **Hero shot:** a wall of 6 to 8 panels, mixed steel and tan, fully stocked with rifles, pistols and ammo. Use this as the first gallery image.
2. **One panel close up:** rifle on top, pistol, ammo and an attachment, with all four slots filled.
3. **Mounting:** crouching with a gun in hand, aimed at an empty panel. Add a caption: "Crouch + right-click".
4. **Slot menu:** the GUI open.
5. **Recipes:** both recipes in the crafting table or JEI.
6. **Variety:** a long tan wall and a long steel wall side by side, showing the random textures.
7. Optional, ZCT pack only: a bunker armoury from ZCT Cities.

### Before you hit publish

- [ ] `.\gradlew build` passes
- [ ] Clean test instance (NeoForge + TaCZ + this jar only): game loads, logo shows on the Mods screen, panels place, mount, take out and break
- [ ] Dedicated server test with a client joining
- [ ] Without TaCZ: NeoForge shows a clean "missing dependency" screen, no crash
- [ ] Tune poses.json for the guns that sit off
- [ ] Check the Angais pixel-art LoRA's Hugging Face page for its licence
- [ ] Project fields filled in, description pasted, logo uploaded, screenshots in
- [ ] Upload the jar as Beta
