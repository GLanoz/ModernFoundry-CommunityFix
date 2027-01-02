# Changelog

## CommunityFix 2.1.1 — 2027-01-02

This release collects the CommunityFix changes since the unofficial 1.6.2 port for Minecraft 1.21.1. It targets NeoForge 21.1.240 and Java 21 and bundles Hilt 1.14 and Sable Companion. Back up your world, remove the previous mod JAR and use the same version on the server and clients.

### Smeltery, Foundry and inventories

- Keep unprocessed items in the controller when a structure breaks or shrinks. Items in inactive slots can be removed or processed once the structure expands. Breaking the controller drops the remaining items once.
- Restore missing item drops from affected containers and preserve slot indices above 255 in large melting inventories.
- Reserve space for the main output and all Foundry byproducts before consuming ore. Space out retries when storage is full.
- Fix cooling, fuel checks and fuel source replacement. Faucets now subtract the amount the destination actually accepts.
- Migrate block and item handlers to NeoForge capabilities and refresh neighboring fluid handlers when connections change.
- Preserve inventory components in tools and handle stacked tanks without duplicating their contents.

### Fluids, potions and casting

- Sneak and right-click a Modern Foundry tank with a single Melting tool to transfer fluid. Excess fluid stays in the tool.
- Preserve the source fluid in Creative mode when filling or emptying tanks. Fix repeated bottling and avoid extra empty containers.
- Restore transfers from potion buckets and slime bottles. Keep potion data in tanks, buckets, copper cans and converted tipped arrows.
- Pour a potion bucket onto a block to create an effect cloud. English and Ukrainian tooltips explain why drinking from the bucket grants 2.5 times the bottled duration for timed effects.
- Fix obsidian melting, honey and rabbit stew fluid tags, plate casts and glass arrowhead recycling. Each glass arrowhead returns 250 mB.
- Update legacy recipe conditions for NeoForge and correct fluid units for Venom, Fiery Liquid and slime.

### Equipment, loot and world interactions

- Restore global loot modifier registration for Severing and necrotic bone drops. Fix arrow piercing and persistent modifier lookups.
- Preserve projectile ownership for shurikens, Glowballs and EFLN. Use precise spawn positions for these projectiles and indestructible item entities.
- Fix fancy frame facing and preserve displayed item rotation. Restore climbing on seared and scorched ladders.
- Restore the staff Embellishment overlay, tinted armor trims and Queen’s Slime lighting. Use the tinted base for supported armor trims when no dedicated sprite exists.
- Restore 126 missing textures and the Lucky overlay for large Cleavers.

### JEI and Creative inventory

- Restore missing Smeltery and World entries after joining a server. Include named material variants such as Crimson and Warped Hyphae.
- Match composite casting inputs to the selected output material, including the wooden base for Nahuatl.
- Fix entity melting and Severing displays for mobs without spawn eggs. Show rabbit stew transfers and hide Embellishment recipes with no compatible equipment.
- Use the active connection’s enchantment registry for worktable recipes and move detailed JEI diagnostics to debug logging.

### Books, interface and translations

- Restore the advancement tab and update item predicates, icons, island discovery, tank checks and starting book conditions for Minecraft 1.21.1.
- Support grouped material tiers in books, restore Slime, Ribcage, Shell and Laces sections, and fix navigation, material descriptions and the Slimy Armor icon.
- Keep the cursor in place when switching stations.
- Add Ukrainian translations for the interface, all six books, Ponder tutorials and Hilt. Thanks to Fursikr for contributing translations.

---

# Historical changelogs

The following entries belong to the Unofficial Port and Modern Foundry projects. Their version numbers and unreleased notes predate the independent CommunityFix release series.

# 1.6.2
* Fixed tools and armor with a tank not exposing their fluid: they can now exchange fluid with tanks and other fluid storage by right-clicking, and with each other in the inventory.
* Slurping a fluid that is not food now puts the tool on a 2 second cooldown.
* Fixed fluid particles rendering a large part of the block texture atlas instead of the fluid.
* Fixed filled tanks dropping as an item that looked empty.
* Fixed the smeltery continuing to use the fuel of a tank that was replaced.
* Fixed the Stoneshield trait never triggering, as its item tag used outdated names and failed to load.
* Fixed a large purple and black square replacing a held tool when a modifier had no matching texture, and added the Luck texture to the large Cleaver.
* Fixed a crash in the creative search when another mod registers a fluid without a fluid type.
* Fixed the smeltery burning fuel from a tank that was broken and replaced.
* Added experimental Ponder tutorials when Create is installed: Melter, casting, Smeltery and Alloyer, plus Create, Applied Energistics 2 and Ice and Fire scenes that only load with those mods.

# 1.6.1
* Rebalanced the Fire, Ice and Lightning Dragonsteel materials, which were far too strong once Tinkers' tool multipliers applied (a cleaver reached 45 attack damage).
    * Head durability lowered from 8000 to 1600, attack from 24 to 4.5 and mining speed from 10 to 9, making them slightly stronger than Manyullyn.
* Fixed missing English names for the Dragonsteel materials, dragon blood fluids and molten Certus Quartz and Fluix, which showed as raw translation keys.

# 1.6.0
* Added Ice and Fire compatibility.
    * Added Fire, Ice and Lightning Dragonsteel tool and armor materials with Ice and Fire's stats (netherite tier), cast from their molten fluids.
    * Added the Dragonfire, Dragonfrost and Dragonstorm modifiers: Dragonfire ignites targets for 15 seconds, knocks them back and smelts mined blocks; Dragonfrost freezes targets in Ice and Fire ice for 15 seconds with Slowness and Mining Fatigue; Dragonstorm strikes targets with lightning on fully charged hits.
    * Added fire, ice and lightning dragon blood fluids as high-temperature smeltery fuels.
* Added Applied Energistics 2 compatibility: Certus Quartz, Fluix and Sky Stone tool materials, plus molten Certus Quartz and Fluix.
* Added Create materials and machine compatibility.
    * Added Brass, Zinc, Andesite Alloy and Rose Quartz tool and armor materials.
    * The Create heated or superheated mixer can now melt ingots, nuggets and blocks into molten metals, mix alloys (brass, bronze, electrum, constantan, invar, rose gold, pewter, steel, amethyst bronze), and fire grout into seared and scorched bricks.
    * The Create compactor can now turn 90 mB of molten metal into ingots.
* Added TerraFirmaCraft compatibility.
    * Bismuth, bismuth bronze, black bronze, sterling silver, wrought iron, cast iron, black steel, red steel and blue steel ingots, double ingots, sheets, double sheets and rods melt into TFC's own metal fluids at TFC's ratios, and those fluids cast back into TFC ingots.
    * The smeltery can mix TFC's alloys: bismuth bronze, black bronze, sterling silver, black steel, red steel and blue steel.
    * TFC double ingots, sheets and rods of shared metals melt into Modern Foundry's molten metals.
    * Added Bismuth Bronze, Black Bronze, Sterling Silver, Wrought Iron, Black Steel, Red Steel and Blue Steel tool and armor materials.
* Fixed being unable to join servers: modifier sync no longer disconnects clients when the enchantment registry is not yet available.
* Fixed a crash when creating a world with TerraFirmaCraft, caused by recipe outputs being queried before Hilt's tag preferences loaded.
* Fixed recipes using soul glass instead of normal glass: common tags now use NeoForge 1.21.1 names (`c:glass_blocks`, `c:glass_panes`, `c:sands`).
* Fixed the sand cast recipe being uncraftable.
* Fixed Tinkers tools not turning trees into Tree Physics / Sable objects in survival; harvesting now fires the block break event.
* Fixed the Seared Heater not dropping its fuel when broken.

# 1.5.0
* Synced with the latest official Tinkers' Construct 1.20.1 changes.
    * Added fancy armor stands (bamboo, bone, necrotic bone, clear), the horn material, the phantom cuirass and the reworked Gold Guard and Chrysophilite.
    * Added edible tool modules, tool inventories dropping when the tool is destroyed, and the upstream balance changes.
    * Fixed fake players causing unpredictable AOE mining.
    * Added the Fuel, Materials and Tool Modification JEI categories.
    * Shields can now take a banner's patterns without its base color using a sky slime bottle.
* Fixed the Melting modifier not filling its tank.
* Fixed part chests and smeltery blocks losing their contents on relog.
* Fixed Tree Physics compatibility: axes are tagged as vanilla axes and no longer fell the whole tree while Tree Physics is installed, unless sneaking.
* Fixed the Kama not shearing sheep, mooshrooms and snow golems.
* Fixed casting tables and basins destroying the cast when broken.
* Added melting recipes for Create crushed ores.
* Fixed a Crafting Station duplication glitch.
* Fixed bows, crossbows and war picks: draw time, loaded ammo, held pose, and the mod's arrows as ammo.

# Unreleased
* Added Create, Sable, and Create Aeronautics compatibility for NeoForge 1.21.1.
    * Create heated mixing now supports molten amethyst bronze, slimesteel, rose gold, pig iron, manyullyn, hepatizon, and Queen's Slime.
    * Create zinc ore, zinc products, and brass now feed complete Zinc and Brass melee, harvesting, and ranged tool materials only while Create is installed.
    * Create pipes, pumps, and tanks now redetect formed smeltery drains and ducts and can transfer or store Modern Foundry fluids through NeoForge capabilities.
    * Embedded Sable Companion and projected shield attack positions out of moving sub-levels before calculating block angles.
    * Registered slime blocks as bouncy Sable surfaces and the Kama as a Simulated rope-cutting tool.
* Fixed smeltery fluid synchronization racing with external pipe transfers.
    * Network packets now snapshot fluid stacks before asynchronous encoding, preventing Mekanism and other compatible fluid pipes from disconnecting clients during imports or exports.
* Fixed Slime armor rendering on Minecraft 1.21.1.
    * Renders every armor material layer through NeoForge's texture hook instead of indexing only the first layer.
    * Applies dye tint only to dyeable layers and ignores armor items assigned to the wrong equipment slot.
* Fixed Nether cobalt ore drops when mined with diamond-tier tools.
    * Added cobalt ore to the vanilla pickaxe and diamond-tool tags; netherite tools qualify through the vanilla diamond-tier tag.
* Built and verified the latest Modern Foundry 1.21.1-4.1.4 NeoForge JAR.
    * SHA-256: `238b86893f814f95341f1fff10bc3bab8c704633f1f17dddb387688f35768ada`.
* Fixed Crafting Station recipes failing to consume compacted-grid inputs.
    * Centered or otherwise shifted 1x1 ore recipes now consume the actual backing slot, preventing infinite crafting and Shift + Right Click inventory filling.
* Fixed common colorless glass tags omitting vanilla glass.
    * Early fuel gauges, tanks, and pane-based smeltery recipes now accept vanilla glass before a smeltery or melter is available.
* Fixed Modern Foundry 1.21.1 island templates not being discoverable by Minecraft.
    * Moved all 25 dirt, sky, earth, blood, and End NBT templates to the singular `data/modernfoundry/structure/` resource path used by 1.21.1.
* Fixed Modern Foundry 1.21.1 floating slime island templates retaining legacy `tconstruct:` NBT IDs.
    * Translated all 25 dirt, sky, earth, blood, and End island templates to the active `modernfoundry` namespace so terrain and slime data markers load.
* Fixed the translated floating-island NBT templates retaining legacy string lengths.
    * Corrected all 2,500 namespace string-length fields so Minecraft can decode the palettes and place the island blocks.
* Fixed Modern Foundry Anvil colors staying stock until a nearby block update.
    * Reloaded anvils now invalidate their cached model data immediately, so the saved manyullyn/material texture is rendered without breaking another block.
* Fixed Anvil material textures not being written to chunk NBT.
    * Added explicit provider-aware `saveAdditional` hooks because the inventory block-entity save path bypasses Hilt's synchronized-data hook.
* Fixed Modern Foundry Anvils losing their material texture after a client/world restart.
    * Migrated retextured table and anvil material block-entity persistence to NeoForge 1.21.1's provider-aware save/load hooks.
* Added GitHub Actions release automation for Modern Foundry.
    * Builds Modern Foundry on every push and publishes only new `mod_version` releases.
* Limited release creation to new `mod_version` values.
    * Repeated pushes continue to build without creating duplicate releases for the same version.
* Fixed Linux GitHub Actions wrapper permissions for the ModernFoundry build.
* Updated the ModernFoundry workflow to fetch the required Hilt release JAR without rebuilding Hilt.
* Fixed Modern Foundry first-person tool and weapon animation handling.
    * Vanilla now owns ordinary equip and swing transforms while custom active-use transforms remain available.
* Fixed Hilt item-layer side UV sampling for Modern Foundry tools and weapons.
    * Added normalized per-side UVs with a 0.1-pixel inset and corrected non-square texture mask indexing while preserving the existing thin extrusion depth.
* Restored NeoForge's native re-equip detection for Modern Foundry tools and weapons.
    * Stack changes now trigger the vanilla equip interpolation while the existing tool-data comparison remains scoped to block-break reset behavior.
* Synchronized the current 4.0.1 build to the local Foundry Prism instance after identifying a stale animation-fix JAR.
* Fixed seared melter and fuel tank crafting and harvesting.
    * Restored the common `c:glass` tag and made both blocks harvestable with a stone pickaxe.
* Fixed ordinary Modern Foundry tools and weapons using the vanilla first-person renderer.
    * Ordinary `ModifiableItem` stacks now use vanilla equip and swing handling, while launcher subclasses retain their custom ranged-use transforms.
* Fixed missing Tinker Station and Tinkers Anvil tool-layout and part-slot icons.
    * Added the existing `modernfoundry:gui/tinker_pattern` directory to Minecraft's block atlas.
* Audited the 1.20.1 tool set against the Modern Foundry 1.21.1 port.
    * Confirmed all 26 requested tool-definition and item-model entries are shipped; no source rewrite was required.
* Restored NeoForge 1.21.1 block-break dispatch for modifiable tools.
    * Area-of-effect mining now reaches the existing server-side harvest logic instead of falling back to the center block only.
    * The event hit face is passed through so side-hit AOE expansion preserves the correct 3x3 plane.
* Restored stack-sensitive melee attributes for Modern Foundry tools and weapons.
    * Computed attack damage and attack speed now reach NeoForge's 1.21.1 item-stack attribute path, allowing vanilla equip interpolation, attack cooldowns, and swing handling.
* Built and verified the latest Modern Foundry 1.21.1-4.0.1 NeoForge JAR.
    * SHA-256: `40ea7a4189f8b3d2624667820c6caef7748386f468808dbc2e49c76acb44e1be`.
* Fixed Modern Foundry fluid contents becoming invisible with shader packs.
    * Fluid block-entity and projectile quads now use the vanilla shader-compatible translucent path, including Hilt's scaled-fluid helper calls.
* Completed the 1.20.1 tool, weapon, and tool-part parity pass for Modern Foundry 1.21.1.
    * Added the missing Jadeite material data, ribcage repair stats and traits, `float`, and worn-armor luck/fortune targeting.
    * Restored the shell and fiery material render fallbacks from the reference data.
    * Verified all 45 tool definitions, 98 material definitions, 93 material-stat files, 93 trait files, and 292 modifier files after the required 1.21.1 namespace/API translations.
* Fixed Enderslime, Skyslime, and Terracube hitboxes being larger than their rendered bodies.
    * Updated their Minecraft 1.21.1 slime base dimensions from the legacy `2.04F` value to `0.52F`.
* Restored complete block harvest-tag coverage from the Tinkers Construct 1.20.1 reference.
    * Restored the axe, hoe, pickaxe, and shovel mineable tags plus the wood, stone, iron, gold, diamond, and netherite tier tags.
    * Kept cobalt ore Diamond+ and seared fuel tanks/melters Stone-tier; all 93 material-stat files match the reference after namespace translation.
* Built and verified the updated Modern Foundry 1.21.1-4.1.4 NeoForge JAR.
    * SHA-256: `145dfb244cdade4dc47faadbef504974e1bae2b509f5fea2f117e787ff0e8fb8`.

* Fixed inventory blocks voiding their contents when opened, filled, or broken.
    * Registered NeoForge item-handler capabilities for stations, anvils, and all Tinkers' chests, and included patterns in the part-chest whitelist.
* Fixed sky slime leaves dropping as blocks instead of saplings.
    * Switched leaf loot generation to NeoForge's native shear-ability condition.
* Fixed black/purple missing textures in JEI modifier icons.
    * Added the existing `modernfoundry:gui/modifiers` directory to Minecraft's block atlas.
* Fixed Part, Tinkers', and Cast Chests deleting their contents when broken.
    * Each chest now drops and clears its live inventory before block-entity removal, and Cast Chests use normal drop handling.
* Increased Part, Tinkers', and Cast Chest slot limits to 64 items.
* Fixed Blood and Ichor slime leaves dropping themselves instead of their saplings.
    * Normal harvesting now follows the regular slime-leaf behavior: matching saplings can drop, while the leaf block is reserved for Silk Touch or shears.
* Fixed slime leaves treating Tinkers shear-capable tools as vanilla shears.
    * Leaf blocks now require the actual shears item or Silk Touch; Kamas, Scythes, and similar tools receive sapling drops instead.

* Fixed slime leaf items rendering invisible in hand and as dropped items.
    * Block-derived item color aliases now preserve an opaque alpha channel for tinted foliage models.
* Fixed Blood slime leaf loot failing to load.
    * Removed the stale reference to the nonexistent `modernfoundry:blood_slime_ball` item so normal harvesting can return Blood slime saplings.
* Fixed slime leaves returning leaf blocks instead of saplings.
    * Earth, Sky, Blood, Ichor, and Ender leaves now use sapling-only harvest outputs; existing slimeball and Fortune behavior is retained.
* Restored regular slime-leaf harvesting behavior.
    * Shears or Silk Touch now return the leaf block, while ordinary breaking rolls the matching sapling, including Greenheart saplings from Earth slime leaves.
    * Existing slimeball and Fortune behavior remains gated to ordinary harvesting.
* Built and verified the updated Modern Foundry 1.21.1-4.1.5 NeoForge JAR.
    * SHA-256: `86f1797b007f1fee023249d4b326e7e2f3a89b8584eb32b913d3ff54f4431a85`.

* Fixed smeltery item serialization with Minecraft 1.21.1 dynamic registries.
    * Melting inventories now use the active registry provider when saving and loading item stacks, preventing enchanted stacks from crashing world ticks.
    * Preserved the existing NBT schema and built-in-lookup compatibility overloads.
* Built and verified the latest Modern Foundry 1.21.1-4.1.6 NeoForge JAR.
    * SHA-256: `fffa8566c1cdc326eb8b93f9e3f7f71f8862615aa38c8c04f1495c458f855eb7`.
* Added native NeoForge fluid capability exposure to smeltery ducts.
    * Compatible fluid transport mods can now import from and export to ducts; the existing drain capability remains available.
* Added FTB Ultimine compatibility for Modern Foundry mining tools.
    * Primary and stone harvest tools are included without changing ordinary tool or weapon behavior.
