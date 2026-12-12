# TaCZ Armoury Gun Displays (`tacz_armoury`), NeoForge 1.21.1

> **Repo:** `JamJoy2/tacz-armoury-gun-displays` (private). This mod builds inside the pack workspace (`JamJoy2/zct-reforged-pack`),
> which holds the shared Gradle build in `zct/`. To set up a fresh PC: clone the pack repo, then run
> `zct\restore-mods.bat` to clone the three mod repos into `zct\zct-cities`, `zct\zct-undead` and `zct\tacz-armoury`.

Display blocks that show real TaCZ guns, ammo and attachments, and (later steps) the stocked armouries ZCT Cities
builds with them: military bases, and a rare hidden armoury in cities.

Status (12 Dec 2026, 0.4.2 released; `stage2-experimental` adds build-permission checks): Wall Display, Ammo Shelf, **Gun Rack** (step 3), attachments sized by type, guns at held size. ZCT Cities stocks the displays in its armouries at worldgen (the self-stocking step below is still to come). A Forge 1.20.1 port lives next door in `forge-1.20.1/`. The version number lives in `gradle.properties` (`mod_version`); docs below say `<version>` instead of repeating it.

## Blocks
- **Wall Display** (steel, tan; four textures each (0.3.1), one picked at random per panel): a 2 px pegboard panel. Click a wall to put it on it (on a floor: it faces you).
  Four slots, as you face it: a long gun across the top half; a pistol bottom left; two small items (ammo or
  attachments) bottom right, stacked (the second above the first). Panels side by side read as one pegboard wall.
  - **Crouch + right-click** with a TaCZ gun / ammo / attachment: it goes in the slot you clicked, or the first free
    one that takes it. (A plain right-click with a gun aims: TaCZ takes it before the block sees it, so crouch-click
    is caught on the client and sent as a packet.) Ammo and attachments also go on with a plain right-click.
  - Right-click empty-handed: takes out what you clicked.
  - Sneak + right-click with both hands empty: the slot menu.
  - Recipes (cheap): 3 iron nuggets over 3 planks = 4 steel; 3 sticks over 3 planks = 4 tan.

## Tuning how items sit
`src/main/resources/assets/tacz_armoury/tacz_armoury/poses.json`: per slot and item kind, an offset (blocks, from the
centre of the panel's front: right, up, out), a rotation (degrees) and a scale. In the dev game, edit the copy in
`build/resources/main/...` or a resource pack at that path and press **F3+T**: no rebuild. Copy good numbers back.

Config: `config/tacz_armoury-client.toml` (`renderDistance`, default 48 blocks; `fitRackGuns`, default true), and per
world `serverconfig/tacz_armoury-server.toml` (Stage 2: `respectBuildPermissions`, default true: only players who may
build at a display can mount or take; adventure / spectator mode and spawn protection look, don't touch).

Tests: `sh core/build.sh` compiles the core and runs LayoutTests with only a JDK, no network. Since Stage 2,
`.\gradlew build` runs them too (`check` depends on `armouryTests`; plain Java on classes the build already compiled).
The Forge 1.20.1 build shares the same core, so one run covers both.

## Layout
```
core/                 plain Java, no Minecraft classes: ItemKind (TaCZ id -> kind), SlotKind, WallLayout (slots,
                      click areas, put / take). core/build.sh = compile + LayoutTests with only a JDK.
src/main/java/.../mod/
  TaczArmoury, Reg, ArmouryConfig, TaczItems (gun type through reflection)
  block/   WallDisplayBlock, WallDisplayBlockEntity (Container, synced to clients)
  menu/    DisplayMenu (filtered slots)
  client/  WallDisplayRenderer (FIXED item render per slot), Poses (poses.json, F3+T), DisplayScreen, ArmouryClient
```

## Plan (agreed 8 Dec 2026)
1. ~~Plan~~  2. Wall Display (this)  3. ~~Floor Rack~~ (0.4.0 Gun Rack: 1 block, 4 upright long guns, reads as a row)
4. Stocking: displays carry a loot table + seed and fill themselves when their chunk first loads; per-slot tables
   from the TaCZ gun index (tools script); believable sets (a gun's own ammo / an attachment it takes); guns on
   display empty. Fill: military ~30%, hidden ~15% (config), with a nice layout.
5. ~~Bunker armoury walls~~ (done in ZCT Cities 0.32.2, /zctcity armoury). DEPOT building: markers in the DEPOT armoury building and bunker/armoury.nbt, swapped for racks by a template
   processor when TaCZ Armoury Gun Displays is installed (air without it). 6. Hidden armoury room in cities (rare).
