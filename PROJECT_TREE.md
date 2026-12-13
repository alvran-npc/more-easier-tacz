# Project File Tree — Version 0.0.5-BETA

```text
More-Easier-TACZ/
├── .github/
│   └── workflows/
│       └── build.yml
├── common/
│   ├── src/
│   │   └── main/
│   │       └── java/
│   │           └── com/
│   │               └── example/
│   │                   └── moreeasiertacz/
│   │                       └── common/
│   │                           └── PriceRules.java
│   └── build.gradle
├── forge/
│   ├── build.gradle
│   ├── README.md
│   └── UNSUPPORTED.md
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
├── neoforge/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/
│   │       │       └── example/
│   │       │           └── moreeasiertacz/
│   │       │               ├── block/
│   │       │               │   └── ArmoryGunTechTableBlock.java
│   │       │               ├── client/
│   │       │               │   ├── AmmoBoxItemDecorator.java
│   │       │               │   ├── ArmoryShopScreen.java
│   │       │               │   └── ClientModEvents.java
│   │       │               ├── compat/
│   │       │               │   └── touhou/
│   │       │               │       └── TouhouMaidAmmoCompat.java
│   │       │               ├── config/
│   │       │               │   └── ShopConfig.java
│   │       │               ├── crafting/
│   │       │               │   └── NetheriteAmmoBoxUpgradeHandler.java
│   │       │               ├── item/
│   │       │               │   ├── AbstractTaczAmmoBoxItem.java
│   │       │               │   ├── NetheriteAmmoBoxItem.java
│   │       │               │   ├── SpatialAmmoBoxItem.java
│   │       │               │   └── SpatialMaidAmmoItem.java
│   │       │               ├── registry/
│   │       │               │   ├── ModBlocks.java
│   │       │               │   ├── ModCreativeTabs.java
│   │       │               │   ├── ModItems.java
│   │       │               │   ├── ModMenus.java
│   │       │               │   └── ModVillagers.java
│   │       │               ├── shop/
│   │       │               │   ├── ArmoryShopMenu.java
│   │       │               │   ├── PurchaseService.java
│   │       │               │   ├── ShopEntry.java
│   │       │               │   └── TaczCatalog.java
│   │       │               ├── villager/
│   │       │               │   └── ArmoryTrades.java
│   │       │               └── MoreEasierTacz.java
│   │       └── resources/
│   │           ├── assets/
│   │           │   └── more_easier_tacz/
│   │           │       ├── blockstates/
│   │           │       │   └── armory_guntech_table.json
│   │           │       ├── lang/
│   │           │       │   ├── en_us.json
│   │           │       │   └── id_id.json
│   │           │       ├── models/
│   │           │       │   ├── block/
│   │           │       │   │   └── armory_guntech_table.json
│   │           │       │   └── item/
│   │           │       │       ├── armory_guntech_table.json
│   │           │       │       ├── netherite_ammo_box.json
│   │           │       │       ├── spatial_ammo_box.json
│   │           │       │       └── spatial_maid_ammo.json
│   │           │       └── textures/
│   │           │           ├── block/
│   │           │           │   ├── armory_guntech_table.png
│   │           │           │   ├── workbench_brass.png
│   │           │           │   ├── workbench_copper.png
│   │           │           │   ├── workbench_glass.png
│   │           │           │   ├── workbench_panel.png
│   │           │           │   ├── workbench_red.png
│   │           │           │   ├── workbench_steel.png
│   │           │           │   ├── workbench_surface.png
│   │           │           │   └── workbench_wood.png
│   │           │           ├── entity/
│   │           │           │   ├── villager/
│   │           │           │   │   └── profession/
│   │           │           │   │       ├── armory_dealer.png
│   │           │           │   │       └── armory_dealer.png.mcmeta
│   │           │           │   └── zombie_villager/
│   │           │           │       └── profession/
│   │           │           │           ├── armory_dealer.png
│   │           │           │           └── armory_dealer.png.mcmeta
│   │           │           ├── gui/
│   │           │           │   └── armory_shop.png
│   │           │           └── item/
│   │           │               ├── netherite_ammo_box.png
│   │           │               ├── spatial_ammo_box.png
│   │           │               └── spatial_maid_ammo.png
│   │           ├── data/
│   │           │   ├── curios/
│   │           │   │   └── tags/
│   │           │   │       └── item/
│   │           │   │           └── ammo_box.json
│   │           │   ├── minecraft/
│   │           │   │   └── tags/
│   │           │   │       ├── block/
│   │           │   │       │   └── mineable/
│   │           │   │       │       └── pickaxe.json
│   │           │   │       └── point_of_interest_type/
│   │           │   │           └── acquirable_job_site.json
│   │           │   └── more_easier_tacz/
│   │           │       ├── loot_table/
│   │           │       │   └── blocks/
│   │           │       │       └── armory_guntech_table.json
│   │           │       └── recipe/
│   │           │           ├── armory_guntech_table.json
│   │           │           ├── netherite_ammo_box.json
│   │           │           ├── spatial_ammo_box.json
│   │           │           └── spatial_maid_ammo.json
│   │           ├── META-INF/
│   │           │   └── neoforge.mods.toml
│   │           ├── logo.png
│   │           └── pack.mcmeta
│   └── build.gradle
├── .gitignore
├── build.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── LICENSE
├── make_ammo_box_assets.py
├── PROJECT_TREE.md
├── README.md
└── settings.gradle
```
