# TaCZ Armoury Gun Displays changelog

## Unreleased (stage2-experimental; the director sets the version)
- **Displays respect build permissions** (Stage 2 P11: "Armoury mounting skips permission checks (grief on servers)"):
  putting things on, taking them off, the crouch slot menu and the crouch + right-click mount packet now need a player
  who may build there (not adventure or spectator mode, not inside spawn protection or outside the world border).
  Core `Access` with tests. Per-world server config `respectBuildPermissions` (default true; false = as before). Both
  Forge 1.20.1 and NeoForge 1.21.1.
- `gradlew build` now runs the core LayoutTests (`check` depends on `armouryTests`).
- Docs: README, CURSEFORGE-PAGE and the Forge README no longer name old 0.4.0 jars (`<version>` from
  gradle.properties); the NeoForge mod description mentions the gun racks.

## 0.4.2 (12 Dec 2026)
- **Crash fix** (player report): crouch + right-click with a TaCZ gun on any ordinary block (e.g. gray stained glass)
  crashed the game (`Cannot get property ... facing`). The client worked out a panel position before checking the
  block was a Wall Display or Gun Rack. It now checks first, and the panel maths falls back safely on a block with no
  facing. Both Forge 1.20.1 and NeoForge 1.21.1.
- **Guns on the Wall Display at held size** (James: "wayyy too big on the wall, make them the same size as when the
  player is holding them"): TaCZ draws a gun in an item frame (FIXED) at twice its held size. The display now reads
  each gun's own thirdperson / fixed scale from TaCZ (packs that set their own sizes are respected; 0.5 if it can't
  be read) and the long gun and pistol slots are 0.94 (the player model's scale). Attachments, ammo and the Gun Rack
  are unchanged.
- **Gun Rack: guns the same size as on the Wall Display** (James: "the gun rack still renders the model a bit
  large ... the wall is the correct size"): the rack now draws each gun at its held size like the wall (pose scale
  0.94 times the gun's thirdperson / fixed scale from TaCZ). Each gun's model is measured once (cached, cleared on
  F3+T) so it stands on the tray, centred in its slot, whatever the pack; anything still taller than 1.6 blocks is
  shrunk. Core RackFit with tests. Client config `fitRackGuns` (on) goes back to the poses' offsets as written. Both
  Forge 1.20.1 and NeoForge 1.21.1.

## 0.4.1 (10 Dec 2026)
- **Gun Rack: guns stand barrel up** (they were upside down, stock up) and a touch smaller (0.85) so four fit
  without crowding. poses.json "gun_rack" rotation is now [0, 125, -90].
- **Attachments sized by type** (James: "make more sense"): the 2x for everything made scopes big and left grips
  tiny. Now grip 3x, laser 2.6x, stock 1.8x, scope 1.7x, muzzle 1.6x, extended mag 1.4x (core AttachmentScale,
  overridable in poses.json "attachment_scale").

## 0.4.0 (10 Dec 2026)
- **Gun Rack** (James: "add in gun stand"): a steel floor rack, four long guns standing barrel up side by side, drawn
  with TaCZ's own models. Crouch + right-click with a gun puts it in the slot you clicked (or the nearest free one);
  right-click empty-handed takes the one you clicked; crouch + right-click with both hands empty opens the slot menu.
  You only bump into the frame; clicks land anywhere over the guns. Racks in a row read as one long rack.
  Recipe: 2 iron nuggets / nugget, stick, nugget / 3 iron ingots -> 2. Poses under "gun_rack" in poses.json.
  Core RackLayout with offline tests.
- **Bigger attachments** (James: "they look way too small"): silencers / muzzle devices, lasers, scopes, stocks and
  grips are drawn 2x on the Wall Display; extended mags stay as they were. The type comes from TaCZ (worked out once
  when the item goes on, not every frame). Tune per type under "attachment_scale" in poses.json (F3+T).
- The slot menu is shared by both displays, each with its own menu type.
- A Forge 1.20.1 build of the same version lives in `tacz-armoury/forge-1.20.1/` (asked for by players).

## 0.3.1 (8 Dec 2026)
- **Held and inventory look** (James: "the icon in the player's hand looks like a black / brown flat square"): the
  Gun Displays used vanilla's block angles, which turned the panel round so you saw its plain back. They now have
  their own item model: a plain pegboard panel (front on both sides), angled for the hotbar, the hand, item frames
  and the ground. The Ammo Shelf's icon and held angle now show its open front too.
- **Four textures per colour** (was three near-identical ones), picked at random when placed: clean, scuffed
  (rubbed patches, scratches, a little faded), stained (a damp or oil stain, drips or rust under some holes) and
  marked (a faint painted tool outline, a strip of tape; hazard tape on steel). Each has its own shade so a wall
  reads as a patchwork, but the hole grid and seams are the same, so panels still line up. Placed blocks get a real
  back (holes through, a brace) and grained / brushed edges instead of flat colour. Generated by tools/gen_pegboard.py.
- ZCT Cities 0.32.5 picks from all four in armouries and stashes (update both together: an older Cities asks for
  variants 0-2 only, a newer one with an older Armoury would skip variant-3 panels).

## 0.3.0 (8 Dec 2026)
- **Ammo Shelf** (James: "a shelf for the ammo box model when placed"): a steel shelf unit, two shelves of three
  spots. Right-click with TaCZ ammo or an ammo box and it stands on the spot you clicked, drawn with TaCZ's own model;
  right-click empty-handed to take it back. Hoppers can fill it (ammo only). Recipe: 6 iron ingots + 2 nuggets -> 2.
  Placement per spot lives in poses.json under "ammo_shelf" (F3+T reloads it). Core ShelfLayout with offline tests.
- ZCT Cities 0.32.4 puts stocked Ammo Shelves along the floor of every bunker armoury.

## 0.2.0 (8 Dec 2026)
- Renamed from ZCT Armoury to **TaCZ Armoury Gun Displays** for release on its own: mod id `tacz_armoury`, package
  `com.jamjoy.taczarmoury`, folder `tacz-armoury/`. Worlds with the old `zct_armoury` blocks lose them (dev only).

## 0.1.2 (8 Dec 2026)
- Pegboard textures from James's ComfyUI (Krea 2 Turbo + 16x16 pixel-art LoRA), three per colour: the block has a
  `variant` state (0-2) picked at random on placement, so a wall of panels varies.
- ZCT Cities 0.32.2 lines every base bunker armoury with these panels (by block id; ~30% stocked) and adds
  `/zctcity armoury` to find them.

## 0.1.1 (8 Dec 2026)
- Guns can be mounted: crouch + right-click on a Wall Display (a plain right-click aims, TaCZ takes it). Caught on
  the client before TaCZ (InteractionKeyMappingTriggered, HIGHEST) and sent as a packet (MountPayload); the server
  checks reach and does the normal insert.
- The two small slots are stacked (second above the first) instead of side by side, so long ammo (RPG rockets)
  doesn't overlap. poses.json moved to match.
- Ammo boxes have their own pose (ammo_box, half the size of loose ammo): the .50 box was drawn huge.

## 0.1.0 (8 Dec 2026)
- New mod, third module of the ZCT build (`tacz-armoury/`), runs in the dev game with the others.
- Wall Display (steel, tan): pegboard panel with a long gun, a pistol and two small slots; click to put / take,
  sneak-click for the slot menu; TaCZ items only (gun type from TaCZ's gun index).
- Items drawn with TaCZ's own models (FIXED); positions in poses.json, reloadable with F3+T.
- Core: ItemKind, SlotKind, WallLayout + LayoutTests (80k checks).
