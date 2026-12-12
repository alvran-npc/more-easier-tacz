# More Easier TACZ

## Version 0.0.2 changes

- Fixed the Armory Dealer profession translation by providing both the 1.21.1 path-only key and the namespaced fallback key in English and Indonesian.
- Reworked the villager profession overlay into a multi-tone teal/slate work coat with pixel-level woven grain, vertical fabric folds, layered highlights/shadows, leather reinforcement, brass fasteners, seam highlights and matching aged zombie-villager artwork.
- Rebuilt the shop screen as a layered metal console with recessed panels, beveled controls, hover illumination and the vanilla UI button click sound.
- Added dynamic gun filters for All, AR, Shotgun, LMG, SMG, Sniper, Pistol, Launcher and Other. Categories appear when the TACZ catalog contains matching guns. Ammo remains one combined list.
- Increased the mod version to 0.0.2.



**Version:** 0.0.2  
**Minecraft:** 1.21.1  
**Java:** 21  
**Supported loader:** NeoForge 21.1.x  
**Mod ID:** `more_easier_tacz`  
**License:** MIT

More Easier TACZ adds an Armory GunTech Table with a live TACZ guns/ammo shop, an Armory Dealer villager profession, and optional infinite TACZ magazine ammo for Touhou Little Maid.

## Compatibility status (checked 2026-12-12)

| Component | 1.21.1 NeoForge | 1.21.1 Forge |
|---|---:|---:|
| Timeless and Classics Zero (TACZ) | Supported | No published Forge build found |
| Touhou Little Maid | Supported | No published Forge build found |

The published TACZ 1.21.1 file is `tacz-neoforge-1.21.1-1.2.0-hotfix2.jar` (CurseForge file ID `10115790`). The published Touhou Little Maid 1.21.1 file is `touhoulittlemaid-1.5.4-neoforge-mc1.21.1.jar` (CurseForge file ID `9881767`). The project's publisher pages list 1.20.1 Forge files, but not Forge 1.21.1 files. Therefore this repository keeps a `forge` placeholder module for the requested multi-loader structure, but deliberately does **not** emit an installable Forge 1.21.1 mod jar. Do not copy a NeoForge jar into a Forge instance.

## Dependencies

Required:
- Minecraft 1.21.1
- Java 21
- NeoForge 21.1.x
- [Timeless and Classics Zero (TACZ)](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero) 1.21.1 NeoForge

Optional:
- [Touhou Little Maid](https://www.curseforge.com/minecraft/mc-mods/touhou-little-maid) 1.21.1 NeoForge

TACZ is declared as a required dependency in `neoforge.mods.toml`. Touhou Little Maid is declared optional. All source references to `EntityMaid` are isolated under `compat/touhou`; the main mod loads that class reflectively only after checking `ModList`.


## Armory table recipe and villager workstation

The Armory GunTech Table uses this shaped recipe (top to bottom):

```text
AAA
%B%
###
```

- `A` = Obsidian
- `%` = Emerald Block
- `B` = Netherite Ingot
- `#` = Diamond Block

The table is a directional, multi-cuboid 3D workbench model. Its instrument board stays behind the work surface and the open drawer side faces the player when placed.

The Armory Dealer POI lists every state of the directional table block. Crucially, `data/minecraft/tags/point_of_interest_type/acquirable_job_site.json` adds `more_easier_tacz:armory_dealer` to the vanilla tag that unemployed villagers search. Without this tag, villagers can ignore the workstation even when the POI and profession registry entries exist. For testing, use an adult unemployed villager (not a Nitwit), place the table within its pathfinding reach, test during daytime/work hours, and allow a short time for its brain to claim the workstation. A villager that has already traded or has a locked profession will not switch to Armory Dealer. If another villager has already claimed the table, a second villager cannot claim it.

## Build

Install a 64-bit JDK 21 and ensure `java -version` reports 21. Then run from the project root:

```bash
./gradlew build
```

On Windows:

```bat
gradlew.bat build
```

The launcher bootstraps Gradle 9.2.1 from the official Gradle distribution service if it is not already cached. The configured NeoForge development runtime is 21.1.268 (Minecraft 1.21.1). Gradle needs network access on its first run to download Gradle, NeoForge, TACZ, and Touhou Little Maid compile/run dependencies.

Expected NeoForge artifact:

```text
neoforge/build/libs/more_easier_tacz-neoforge-0.0.2.jar
```

The `forge` module is documentation-only and does not create a Forge jar, for the compatibility reason above. `./gradlew build` builds the common library and supported NeoForge artifact. The `common` module output is bundled into the NeoForge jar, so you install only one mod jar.

## Install

1. Install Minecraft 1.21.1 with NeoForge 21.1.x.
2. Put the 1.21.1 NeoForge TACZ jar in the instance `mods` folder.
3. Optionally put Touhou Little Maid 1.21.1 NeoForge in `mods`.
4. Put `more_easier_tacz-neoforge-0.0.2.jar` in `mods`.
5. Launch once. The mod creates `config/more_easier_tacz.json` with defaults.

Both client and dedicated server need matching mod versions. TACZ gun packs remain managed by TACZ; this mod enumerates the runtime CommonGunIndex and CommonAmmoIndex sets so registered packs appear without editing this mod.

## Configuration

The generated file is `config/more_easier_tacz.json`:

```json
{
  "priceMultiplier": 1.0,
  "ammoBundleStacks": 1,
  "unknownGunPrice": 8,
  "fallbackAmmoPrice": 2,
  "enableVillagerProfession": true,
  "maidInfiniteAmmo": true,
  "gunPriceOverrides": {
    "tacz:modern_kinetic_gun_example": 10
  },
  "ammoPriceOverrides": {
    "tacz:556x45mm": 2
  }
}
```

- Guns cost diamonds. Base prices are selected by TACZ gun type: pistol 3, SMG 5, shotgun 6, rifle 7, sniper 10, machine gun 12; unknown types use `unknownGunPrice`.
- Ammo costs emeralds. Base prices are 1–3 emeralds based on the registered ammo stack size; `fallbackAmmoPrice` applies to unusual larger stack sizes.
- Overrides are keyed by the full TACZ resource ID, for example `tacz:556x45mm`.
- `priceMultiplier` applies after the override/base price and is rounded up.
- `ammoBundleStacks` is the number of TACZ ammo stacks sold in one shop purchase (1–16). Each stack respects the ammo index's `getStackSize()` value.
- `enableVillagerProfession` gates acquisition of the POI and trade registration.
- `maidInfiniteAmmo` refills a TACZ maid's magazine on the server-side entity tick.

Restart the game/server after editing the JSON file.

## Features

### Armory GunTech Table

- Block, BlockItem, creative tab, recipe, block model/state, placeholder texture, self-drop loot table, and pickaxe mineable tag.
- Server opens the menu. The client sends only a menu button ID; the server recomputes the TACZ entry, validates the current currency and item availability, charges emeralds/diamonds, and gives the registered TACZ item.
- Full inventories do not delete purchases: remaining output is dropped at the player's feet.
- Guns and ammo are built using TACZ's `GunItemBuilder` and `AmmoItemBuilder`, not unrelated attachments or generic registry listing.

### Armory Dealer

- A dedicated POI and profession use all states of the Armory GunTech Table. Its POI ID is included in `minecraft:acquirable_job_site`, allowing unemployed villagers to discover it.
- Work sound uses the vanilla weaponsmith sound; a profession texture placeholder is supplied.
- Villager trade listings are registered for levels 1–5. The actual TACZ catalog is selected lazily when an offer is generated, so packs loaded during server resource/data initialization can be included.
- Guns are paid with diamonds and ammo with emeralds. Higher levels allow more expensive guns.
- Vanilla `MerchantOffer` uses max-use, XP, and price-multiplier values so standard villager restocking/XP remains in place.

### Infinite Ammo for Maids

The optional compat uses `EntityTickEvent.Pre` (server side) to top up the main-hand TACZ magazine for `EntityMaid` only. The current Touhou Little Maid TACZ task checks `ShootResult.NO_AMMO` and enters its reserve-ammo search/reload path at the empty-magazine branch; keeping the magazine filled before the maid tick avoids that normal magazine-empty path. No player or non-maid entity is touched.

This is a minimal, safe event hook rather than a Mixin into a private task method. It guarantees the ordinary magazine-fed case; weapons configured with custom reserve/inventory-feed behavior, custom Lua scripts, or unusual TACZ firing implementations need manual validation. This feature does not create ammo items and does not modify player ammo behavior.

## Manual test checklist

- [ ] Launch Minecraft 1.21.1 with NeoForge, TACZ, and this mod.
- [ ] Craft/place the Armory GunTech Table and open it with right-click.
- [ ] Confirm Guns and Ammo tabs populate from the TACZ indexes, including a separately installed gun pack.
- [ ] Buy a gun with diamonds and verify the gun is a real TACZ `IGun` item.
- [ ] Buy ammo with emeralds and verify the stack uses the correct TACZ ammo ID.
- [ ] Fill inventory, buy again, and confirm overflow appears as a dropped item rather than disappearing.
- [ ] Put an unemployed villager near the table; confirm it claims the workstation and becomes Armory Dealer.
- [ ] Level the villager and confirm randomized gun/ammo trades unlock across all five levels, restock, and grant XP.
- [ ] With Touhou Little Maid installed, give a maid a magazine-fed TACZ gun and verify sustained firing without reserve ammo items in maid inventory or containers.
- [ ] Verify a player still consumes ammunition normally.
- [ ] Remove Touhou Little Maid and launch again; confirm the mod loads without a `ClassNotFoundException` for `EntityMaid`.
- [ ] Launch a dedicated server to verify no client-only classes are referenced by common/server setup.

## Assumptions and limitations

1. Only NeoForge 1.21.1 is a supported runtime target in this release. The Forge module is deliberately non-publishing until TACZ publishes a compatible Forge 1.21.1 build.
2. The runtime index APIs confirmed for TACZ 1.21.1 are `TimelessAPI.getAllCommonGunIndex()`, `getAllCommonAmmoIndex()`, `getCommonGunIndex()`, and `getCommonAmmoIndex()`. Attachments are not enumerated.
3. TACZ stack builders in the 1.21.1 source are `GunItemBuilder` (requires a registry lookup provider) and `AmmoItemBuilder`.
4. The maid refill event is based on the current Touhou Little Maid TACZ task's magazine-empty/reload behavior. It is intentionally server-side and scoped to `EntityMaid`; bespoke feed modes require game testing.
5. Build execution is not claimed as verified in this packaged source. Compile/runtime verification requires Gradle dependency resolution and the actual TACZ/Touhou Little Maid jars in a JDK 21 environment.

## Project layout

The complete file-by-file tree is in [`PROJECT_TREE.md`](PROJECT_TREE.md).

## License

MIT. See `LICENSE`.

## Build otomatis melalui GitHub Actions

Project ini sudah menyertakan workflow `.github/workflows/build.yml`. Setelah project diunggah ke repository GitHub:

1. Buka repository GitHub, lalu pilih tab **Actions**.
2. Pilih workflow **Build More Easier TACZ**.
3. Klik **Run workflow** → **Run workflow**. Kamu juga bisa memicu build dengan push ke branch `main`.
4. Tunggu sampai workflow selesai dengan status hijau.
5. Buka hasil run tersebut, gulir ke bagian **Artifacts**, lalu unduh `more-easier-tacz-neoforge-0.0.2`.
6. Ekstrak ZIP artifact; file `.jar` ada di dalamnya. Pasang JAR itu ke folder `mods` pada instance NeoForge 1.21.1 bersama dependency TACZ.

Untuk membuat GitHub Release sekaligus melampirkan JAR, buat dan push tag `v0.0.2`:

```bash
git tag v0.0.2
git push origin v0.0.2
```

Workflow akan membangun project dan melampirkan `more_easier_tacz-neoforge-0.0.2.jar` ke GitHub Release untuk tag tersebut. Jika versi mod diubah, sesuaikan nama file pada langkah release di `.github/workflows/build.yml`.

**Catatan:** GitHub Actions hanya menjalankan build; ia tidak memperbaiki error kompilasi secara otomatis. Jika build gagal, buka run yang gagal → langkah **Build NeoForge mod** → salin bagian error Gradle untuk diperiksa. Forge 1.21.1 tetap tidak menghasilkan JAR karena TACZ 1.21.1 yang menjadi dependency wajib tidak menyediakan build Forge.

## Troubleshooting GitHub Actions: CurseMaven dependency not found

If Gradle reports that it cannot find `curse.maven:timeless-and-classics-zero-1028108:10115790` or `curse.maven:touhou-little-maid-355044:9881767`, check that the `neoforge` project declares the CurseMaven repository directly in `neoforge/build.gradle`. The NeoForge ModDev plugin can add project-level repositories, which may cause repositories declared only in `settings.gradle` to be ignored when `RepositoriesMode.PREFER_PROJECT` is used. The project now declares:

```gradle
repositories {
    maven {
        name = 'CurseMaven'
        url = uri('https://www.cursemaven.com')
        content {
            includeGroup 'curse.maven'
        }
    }
}
```

The dependency coordinates correspond to the CurseForge file IDs linked in the project: TACZ `10115790` and Touhou Little Maid `9881767`. After pulling this change, rerun the GitHub Actions workflow.

## Troubleshooting GitHub Actions

### `HorizontalDirectionalBlock` requires `codec()`

Minecraft 1.21.1 makes `HorizontalDirectionalBlock#codec()` abstract. Every custom subclass must provide its own `MapCodec`. `ArmoryGunTechTableBlock` now declares `CODEC = simpleCodec(ArmoryGunTechTableBlock::new)` and returns it from `codec()`. If you are updating an older GitHub checkout, replace `neoforge/src/main/java/com/example/moreeasiertacz/block/ArmoryGunTechTableBlock.java` with the version in this source package.

### `MenuScreens.register(...) has private access`

For NeoForge 1.21.1, register container screens with `RegisterMenuScreensEvent` on the mod event bus. Do not call `MenuScreens.register(...)` from `FMLClientSetupEvent`. The source in this project uses `ClientModEvents.registerScreens(RegisterMenuScreensEvent)` for this purpose.


## 0.0.2 visual update notes

- The Armory Dealer name is supplied under both `entity.minecraft.villager.armory_dealer` (the 1.21.1 path-only key) and `entity.minecraft.villager.more_easier_tacz.armory_dealer` as a namespaced fallback, in English and Indonesian.
- Villager and zombie-villager profession overlays use 64x64 transparent villager-UV textures. The new outfit has a shaded teal/slate cloth coat, darker side folds, visible seams, leather reinforcement, a pocket and brass fasteners. Head UVs remain transparent so the biome villager head/hat is not painted over.
- The Armory GunTech Table model retains the connected lower steel skid between the four feet to close the open ground gaps visible below the workbench.
- The shop screen is a layered metal console with a three-panel preview/catalogue/details layout, recessed glass-like item preview, beveled controls, corner rivets, selected-row illumination, mouse-hover highlights and the vanilla `UI_BUTTON_CLICK` sound for UI interactions.
- Guns can be filtered by dynamically populated categories: All, AR, Shotgun, LMG, SMG, Sniper, Pistol, Launcher and Other. Empty categories are hidden. Ammo remains in one combined list without subcategories.
