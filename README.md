# More Easier TACZ

## Version 0.0.5-BETA changes

- Added a compact rotating ammo preview decorator to `Spatial Ammo Box` and `Netherite Ammo Box`. The overlay renders a small ammo item icon inside a recessed 10x10 badge at the top-left of the inventory slot, away from the stack-count text. `Spatial Ammo Box` cycles through each registered caliber once per second; `Netherite Ammo Box` displays its one stored caliber. This is client-side presentation only and does not modify ammo data.
- Registered the item decorator through NeoForge `RegisterItemDecorationsEvent`, so the same small display is used anywhere the normal item-decoration pipeline is rendered, including compatible Curios item slots.
- Added optional metadata dependencies for Curios API (`curios`, 9.6.1+) and `[TaCZ] Curios For Ammo Box` (`curios_for_ammo_box`, 1.2.1+). The addon slot accepts `Spatial Ammo Box` and `Netherite Ammo Box` through the `curios:ammo_box` item tag. No Curios API classes are linked from the mod, so both integrations remain optional and the ammo boxes continue working in normal inventory without Curios.
- Reduced and standardized the inventory/held display transforms for `Spatial Ammo Box`, `Netherite Ammo Box`, and `Armory GunTech Table` so their custom cuboid models stay within the hand and inventory presentation area.
- Tightened shop UI clipping. Panel headers now use their own panel widths; long labels are ellipsized, and each catalog item name is sized against the remaining space before its price and currency icon so translated or long TACZ item names do not spill across panel borders.
- Added a 20-server-tick (1 second) empty-magazine cooldown to `Spatial Maid Ammo`. The maid waits after its magazine becomes empty before the infinite reserve refills it. It still only affects `EntityMaid` carrying the token and does not affect players or ordinary mobs.

### Optional Curios installation

For the 1.21.1 NeoForge compatibility path, install:

- Curios API `9.6.1+1.21.1`.
- `[TaCZ] Curios For Ammo Box` `1.2.1` for NeoForge 1.21.1.

Both are optional. Without them, `Spatial Ammo Box` and `Netherite Ammo Box` continue to work through the normal TACZ inventory ammo-box search. With the addon installed, the two items are included in the Curios `ammo_box` item tag and can be equipped in its ammo-box slot. The implementation does not add a second Curios slot.

### Version 0.0.5-BETA manual checks

- [ ] Insert at least two different TACZ ammo items into a Spatial Ammo Box. Confirm the small preview icon changes to the next stored caliber about once per second.
- [ ] Insert a different ammo type into a Netherite Ammo Box after emptying its previous contents. Confirm its one stored caliber is displayed.
- [ ] Verify the preview badge remains inside the 16x16 inventory slot and does not cover the stack count at the bottom-right.
- [ ] Check the Armory GunTech Table in inventory, hotbar, first-person hand, third-person hand, and as a dropped item.
- [ ] Open the shop in English and Indonesian. Verify panel titles, long weapon names, item details, prices, and buttons remain inside their borders.
- [ ] With Curios API and `[TaCZ] Curios For Ammo Box` installed, equip both Spatial and Netherite Ammo Boxes in the addon's ammo-box Curios slot and test reloading.
- [ ] Remove both Curios mods and launch again. Verify the mod loads and both ammo boxes remain usable from normal inventory.
- [ ] Give a maid `Spatial Maid Ammo` and a magazine-fed TACZ gun. Empty the magazine and verify there is approximately one second of delay before it refills. Verify players are unaffected.

## Version 0.0.4 changes

- Reworked `Spatial Ammo Box` into a multi-caliber infinite ammo box. Right-click ammo stacks onto the box in the inventory to register multiple distinct TACZ ammo IDs. Each registered caliber becomes infinite for matching guns; calibers that have not been added are not supplied. Ammo samples are not consumed. The implementation uses TACZ's `IAmmoBox` contract and a private `SpatialAmmoTypes` list in `minecraft:custom_data`; it does not set TACZ's universal `AllTypeCreative` flag, because that flag would allow every caliber without insertion.
- Replaced the flat generated icons for `Spatial Ammo Box` and `Netherite Ammo Box` with custom cuboid item models. The models have a separate raised lid, corner guards, front latch, carry handle, rear hinges, and face-mapped pixel-art texture atlases. `Spatial Maid Ammo` is unchanged.
- `Netherite Ammo Box` behavior and `Spatial Maid Ammo` behavior are unchanged from 0.0.3.

## Version 0.0.3 changes

- Replaced the previous maid magazine auto-top-up behavior with the `Spatial Maid Ammo` token. The token is a plain item recognized only by the optional Touhou Little Maid compatibility module; it is not a TACZ ammo item or ammo box, so players and regular mobs cannot use it. With the token in a maid's available inventory, a magazine-fed TACZ weapon is refilled only when its magazine reaches zero, preserving normal firing cadence and the gun's empty-magazine/reload cooldown.
- Added `Spatial Ammo Box`, a TACZ `IAmmoBox` compatible item. In 0.0.3 it bound one ammo type; in 0.0.4 it stores multiple distinct ammo IDs and supplies each registered type infinitely. It does not consume sample ammo stacks.
- Added `Netherite Ammo Box`, a normal TACZ-compatible ammo box that stores one ammo type and consumes the stored count on reload. It can be filled and unloaded like TACZ's official box. Its effective storage limit is `Integer.MAX_VALUE` (2,147,483,647 rounds), because TACZ's `IAmmoBox` contract stores the count as a Java `int`; this is a technical cap rather than a practical gameplay capacity. When upgrading a Diamond Ammo Box, the crafting event transfers its stored ammo ID and count into the Netherite result.
- Added recipes for all three items. The Spatial Maid Ammo recipe and its creative-tab entry are gated on Touhou Little Maid being installed. Both player ammo-box upgrade recipes require the TACZ Diamond Ammo Box data component (`Level: 2`).

### Crafting recipes

`Spatial Maid Ammo` (available only when Touhou Little Maid is loaded):

```text
AAA
BCB
XXX
```

- `A` = Netherite Ingot
- `B` = Obsidian
- `C` = Netherite Block
- `X` = Iron Block

`Spatial Ammo Box` (three TACZ Diamond Ammo Boxes):

```text
MMM
CDC
HHH
```

- `M` = TACZ Diamond Ammo Box (`tacz:ammo_box`, `Level: 2`)
- `C` = Netherite Block
- `D` = Beacon
- `H` = Nether Star

`Netherite Ammo Box` (Diamond Ammo Box upgrade):

```text
XBX
XCX
XXX
```

- `X` = Any plank (`#minecraft:planks`)
- `B` = TACZ Diamond Ammo Box (`tacz:ammo_box`, `Level: 2`)
- `C` = Netherite Upgrade Smithing Template

The item icons, item models, and English/Indonesian tooltips are included in the resource pack.

## Compatibility and implementation notes

- Target: Minecraft 1.21.1, Java 21, NeoForge. TACZ remains a required dependency; Touhou Little Maid remains optional.
- TACZ's 1.21.1 `IAmmoBox`/`AmmoBoxItemDataAccessor` API stores ammo ID and count in the item's `minecraft:custom_data` component. The two player-facing boxes implement that API so TACZ's own gun reload/reserve search can recognize them. The Spatial Maid Ammo remains a plain token and is handled only by the isolated maid compatibility hook.
- `Spatial Ammo Box` stores multiple registered ammo IDs in the `SpatialAmmoTypes` custom-data list. `isAmmoBoxOfGun` compares the gun's TACZ ammo ID against that list, and matching guns receive `Integer.MAX_VALUE` from `getAmmoCount`; `setAmmoCount` is intentionally a no-op. This creates per-caliber unlimited behavior without enabling TACZ's universal `AllTypeCreative` mode.
- `Netherite Ammo Box` continues to store one ammo type at a time, consumes ammunition as it is reloaded, and uses the normal TACZ ammo item builders to return stored ammunition to the inventory.
- `Spatial Maid Ammo` only applies to `EntityMaid`. The optional compatibility class is loaded by reflection only after `touhou_little_maid` is detected. It checks the maid's available inventory and is server-side.
- The maid token implementation replenishes a magazine only after it has reached zero, not every tick while firing. This is intended to preserve normal magazine use and reload delays. Custom TACZ feed types, weapons with unusual reload code, and TLM updates should be manually verified.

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

### Spatial Maid Ammo

The optional compat recognizes the `Spatial Maid Ammo` token in the maid's available inventory. On the server, it only refills an `EntityMaid` main-hand TACZ magazine after the magazine reaches zero. It does not keep the magazine permanently topped up during firing and it does not affect players or ordinary mobs. See the version 0.0.3 compatibility notes above for the intended reload cadence and limitations.

## Manual test checklist

- [ ] Launch Minecraft 1.21.1 with NeoForge, TACZ, and this mod.
- [ ] Craft/place the Armory GunTech Table and open it with right-click.
- [ ] Confirm Guns and Ammo tabs populate from the TACZ indexes, including a separately installed gun pack.
- [ ] Buy a gun with diamonds and verify the gun is a real TACZ `IGun` item.
- [ ] Buy ammo with emeralds and verify the stack uses the correct TACZ ammo ID.
- [ ] Fill inventory, buy again, and confirm overflow appears as a dropped item rather than disappearing.
- [ ] Put an unemployed villager near the table; confirm it claims the workstation and becomes Armory Dealer.
- [ ] Level the villager and confirm randomized gun/ammo trades unlock across all five levels, restock, and grant XP.
- [ ] With Touhou Little Maid installed, place `Spatial Maid Ammo` in the maid's available inventory and give her a magazine-fed TACZ gun. Verify the magazine can empty, the normal empty/reload cooldown is respected, and the maid resumes firing without reserve ammo stacks.
- [ ] Remove `Spatial Maid Ammo` from the maid and verify normal ammunition requirements return.
- [ ] Confirm a player and an ordinary mob cannot use `Spatial Maid Ammo`.
- [ ] Put several different TACZ ammo stacks in inventory. Hold `Spatial Ammo Box` and right-click each ammo stack (or hold ammo and right-click the box). Verify the sample stacks are not consumed and every distinct ammo ID is added to the same box.
- [ ] Confirm the tooltip shows the registered-caliber count/list and that inserting the same ammo type twice does not duplicate it.
- [ ] Reload guns using several registered ammo types with no loose reserve ammo; verify each matching caliber is infinite.
- [ ] Try a gun whose ammo ID has not been added; verify the Spatial Ammo Box does not provide it. Add that caliber and verify it works afterward.
- [ ] Save and reload the world; verify the Spatial Ammo Box retains its full list of registered ammo IDs.
- [ ] Hold `Netherite Ammo Box`, right-click loose TACZ ammo to store it, and verify the ammo stack is consumed. Reload a matching gun and confirm the stored count decreases.
- [ ] Right-click an empty inventory slot while holding `Netherite Ammo Box`; verify stored ammo is returned. Check that a different ammo type cannot be mixed until the box is emptied.
- [ ] Confirm the Spatial Ammo Box and Netherite Ammo Box recipes accept the TACZ Diamond Ammo Box (Level 2), not the Iron/Gold versions.
- [ ] Fill a Diamond Ammo Box with a known ammo type and count, upgrade it to Netherite, and confirm the ammo type/count are preserved.
- [ ] Remove Touhou Little Maid and launch again; confirm the mod loads without a `ClassNotFoundException` for `EntityMaid`, the maid-only recipe is hidden, and the maid-only token does not appear in the creative tab.
- [ ] Launch a dedicated server to verify no client-only classes are referenced by common/server setup.

## Assumptions and limitations

1. Only NeoForge 1.21.1 is a supported runtime target in this release. The Forge module is deliberately non-publishing until TACZ publishes a compatible Forge 1.21.1 build.
2. The runtime index APIs confirmed for TACZ 1.21.1 are `TimelessAPI.getAllCommonGunIndex()`, `getAllCommonAmmoIndex()`, `getCommonGunIndex()`, and `getCommonAmmoIndex()`. Attachments are not enumerated.
3. TACZ stack builders in the 1.21.1 source are `GunItemBuilder` (requires a registry lookup provider) and `AmmoItemBuilder`.
4. The `Spatial Ammo Box` uses TACZ's normal `IAmmoBox` lookup path. Guns configured for inventory-fed ammunition (`FeedType.INVENTORY`) do not use ammo boxes in TACZ's `AbstractGunItem.canReload` flow, so those special guns cannot draw from either custom ammo box without a separate TACZ hook.
5. `Spatial Ammo Box` has an effectively infinite count only for ammo IDs recorded in its custom-data list; its `setAmmoCount` is deliberately a no-op. The box still depends on TACZ gun indexes being available for each gun-to-ammo mapping.
6. The maid refill event runs after the maid entity tick and replenishes only an empty main-hand TACZ magazine when the Spatial Maid Ammo token exists in `getAvailableInv(true)`. This preserves the ordinary AI empty-magazine cooldown, but custom feed modes and unusual weapons still require game testing.
7. Build execution is not claimed as verified in this packaged source. Compile/runtime verification requires Gradle dependency resolution and the actual TACZ/Touhou Little Maid jars in a JDK 21 environment.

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
5. Buka hasil run tersebut, gulir ke bagian **Artifacts**, lalu unduh `more-easier-tacz-neoforge-0.0.5-BETA`.
6. Ekstrak ZIP artifact; file `.jar` ada di dalamnya. Pasang JAR itu ke folder `mods` pada instance NeoForge 1.21.1 bersama dependency TACZ.

Untuk membuat GitHub Release sekaligus melampirkan JAR, buat dan push tag `v0.0.5-BETA`:

```bash
git tag v0.0.5-BETA
git push origin v0.0.5-BETA
```

Workflow akan membangun project dan melampirkan `more_easier_tacz-neoforge-0.0.5-BETA.jar` ke GitHub Release untuk tag tersebut. Jika versi mod diubah, sesuaikan nama file pada langkah release di `.github/workflows/build.yml`.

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


## 0.0.3 visual update notes

- The Armory Dealer name is supplied under both `entity.minecraft.villager.armory_dealer` (the 1.21.1 path-only key) and `entity.minecraft.villager.more_easier_tacz.armory_dealer` as a namespaced fallback, in English and Indonesian.
- Villager and zombie-villager profession overlays use 64x64 transparent villager-UV textures. The new outfit has a shaded teal/slate cloth coat, darker side folds, visible seams, leather reinforcement, a pocket and brass fasteners. Head UVs remain transparent so the biome villager head/hat is not painted over.
- The Armory GunTech Table model retains the connected lower steel skid between the four feet to close the open ground gaps visible below the workbench.
- The shop screen is a layered metal console with a three-panel preview/catalogue/details layout, recessed glass-like item preview, beveled controls, corner rivets, selected-row illumination, mouse-hover highlights and the vanilla `UI_BUTTON_CLICK` sound for UI interactions.
- Guns can be filtered by dynamically populated categories: All, AR, Shotgun, LMG, SMG, Sniper, Pistol, Launcher and Other. Empty categories are hidden. Ammo remains in one combined list without subcategories.


### Git ignore note (0.0.3 source fix)

The root `.gitignore` now ignores only the runtime `/config/` directory. It no longer ignores Java package folders named `config`, such as `neoforge/src/main/java/com/example/moreeasiertacz/config/ShopConfig.java`. This is required for GitHub Actions to compile the NeoForge module.


## 0.0.4 ammo box update notes

- The Spatial and Netherite ammo boxes now use custom 3D item models rather than `minecraft:item/generated` sprite planes. The geometry is item-model cuboid geometry rendered by Minecraft, with a raised lid, metal guards, latch, handle, and hinges.
- The Spatial Ammo Box accepts several ammo types at once. Each ammo stack right-clicked onto the box registers its `IAmmo` ammo ID in `SpatialAmmoTypes`; sample ammunition is deliberately retained. Repeated insertion of the same caliber is ignored with a status message.
- The spatial box supplies infinite reserve ammo only for IDs recorded in its list. Internally, its `IAmmoBox.isAmmoBoxOfGun` checks the gun's TACZ index ammo ID; `getAmmoCount` returns `Integer.MAX_VALUE` for the non-empty box, and `setAmmoCount` does not consume it. The all-type creative flag remains disabled by default.
- `Netherite Ammo Box` and `Spatial Maid Ammo` source behavior is intentionally unchanged in this update.


## 0.0.4 compile fix

- Corrected the Minecraft 1.21.1 `SlotAccess` import in `SpatialAmmoBoxItem` to `net.minecraft.world.entity.SlotAccess`. The `overrideOtherStackedOnMe` method signature remains unchanged.


## 0.0.5-BETA implementation notes

- `AmmoBoxItemDecorator` is registered for the Spatial and Netherite ammo-box items through `RegisterItemDecorationsEvent`. It creates the visual icon from the stored TACZ ammo ID and draws it in a small recessed badge at the top-left of the item slot. Spatial boxes cycle the stored ammo IDs on a 20-tick interval; Netherite boxes show their single stored ID. The display is not the ammo storage mechanism.
- Curios compatibility is data-driven through `data/curios/tags/item/ammo_box.json`. It appends both custom box item IDs to the Curios ammo-box tag used by `[TaCZ] Curios For Ammo Box`. Both Curios mods are optional metadata dependencies; no Curios classes are imported by this mod. The expected Curios slot identifier is `ammo_box`, matching the addon's slot.
- The shop's title clipping is panel-specific (`PREVIEW_W`, `LIST_W`, `DETAILS_W`), and row item-name width is computed from the remaining space before the price. Overflow is represented with an ellipsis.
- `Spatial Maid Ammo` now waits 20 server ticks from the first server tick that observes an empty magazine for the held TACZ gun, then refills that magazine. The state is keyed by maid and gun ID and clears when the magazine is no longer empty or the token is removed.

## 0.0.5-BETA dependencies

- Required: NeoForge 21.1.x, Minecraft 1.21.1, TACZ 1.2.0+ (NeoForge).
- Optional: Touhou Little Maid 1.5.0+, Curios API 9.6.1+, and `[TaCZ] Curios For Ammo Box` 1.2.1+.
- For the Curios integration, install Curios API and the Curios For Ammo Box addon on both client and server. The addon itself depends on Curios API and TACZ. If neither Curios mod is installed, ordinary inventory ammo-box use remains available.
