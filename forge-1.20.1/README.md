# TaCZ Armoury Gun Displays — Forge 1.20.1 (`tacz_armoury`)

A port of the NeoForge 1.21.1 mod in the folder above (`..`) (since 0.4.0, 10 Dec 2026; kept in step with it, version in `gradle.properties`), because a player on CurseForge asked for
1.20.1. Same blocks, ids, recipes, poses and behaviour: Wall Display (steel, tan), Ammo Shelf, Gun Rack, small
attachments drawn 2x. Needs Timeless and Classics Zero (TaCZ) 1.1.x for Forge 1.20.1.

## Build
```
cd zct\tacz-armoury\forge-1.20.1
.\gradlew build      # build\libs\tacz_armoury-1.20.1-<version>.jar (mod_version in gradle.properties)
```
Its own Gradle build (Java 17, ModDevGradle's Forge flavour), not part of `zct\`'s NeoForge build. The first build
downloads Forge 47 and Minecraft 1.20.1 (a few minutes). The plain-Java core (`ItemKind`, `WallLayout`, `ShelfLayout`,
`RackLayout`, `AttachmentScale`) is **shared** from `../core`, so its tests (`sh ../core/build.sh`)
cover both versions.

## Test
Make a Forge 1.20.1 instance in CurseForge with TaCZ (1.20.1) and drop this jar in its `mods` folder. Check: panels,
shelf and rack place and break; crouch + right-click mounts guns; empty hand takes; crouch + empty hand opens the slot
menu; attachments look 2x; a dedicated server with a client joining.

## What differs from 1.21.1 (only the Minecraft side)
| 1.21.1 NeoForge | 1.20.1 Forge |
|---|---|
| `useItemOn` / `useWithoutItem` | one `use()` that calls both helpers |
| `loadAdditional(tag, registries)` | `load(tag)` |
| NeoForge payload `MountPayload` | Forge `SimpleChannel` + `MountPacket` |
| `RegisterMenuScreensEvent` | `MenuScreens.register` in client setup |
| render box on the renderer | `getRenderBoundingBox()` on the block entity |
| `recipe/`, `loot_table/`, `tags/block/` | `recipes/`, `loot_tables/`, `tags/blocks/`, plus `pack.mcmeta` |

When you change the 1.21.1 mod, make the same change here (resources can be copied over, but keep the folder names
above and the `{"item": ...}` recipe results).
