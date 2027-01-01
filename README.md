# Modern Foundry – CommunityFix

An independently maintained, unofficial fork for **Minecraft 1.21.1 on NeoForge**. Build modular tools and weapons, cast parts from molten metals, and customize your equipment with materials, traits, and modifiers.

**[Download the latest release](https://github.com/GLanoz/ModernFoundry-CommunityFix/releases/latest)** · [Release notes](https://github.com/GLanoz/ModernFoundry-CommunityFix/releases)

## Installation

Use **Java 21** and **NeoForge for Minecraft 1.21.1**. The reference setup for CommunityFix is NeoForge 21.1.240.

1. Back up your world before upgrading.
2. Download the CommunityFix `.jar` from the release assets and place it in your `mods` folder. Remove the previous mod JAR first. CommunityFix uses the `modernfoundry` mod ID, so install only one build of that mod.
3. For multiplayer, use the same CommunityFix build on the server and all clients.

**[Hilt](https://github.com/Modern-Mods/Hilt) and [Sable](https://github.com/ryanhcode/sable) Companion are bundled.** You do not need to download them separately for CommunityFix.

## What CommunityFix adds

- Fixes for smeltery and foundry inventories, fluid handling, casting, and loot drops.
- Improved JEI recipe displays for composite materials and search results for material variants.
- Restored tool textures and advancements for Minecraft 1.21.1.
- Ukrainian translations for the interface, in-game books, Ponder tutorials, and [Hilt](https://github.com/Modern-Mods/Hilt).

## Optional Create integration

[Create](https://github.com/Creators-of-Create/Create) adds ways to automate metal processing using mixers, pipes, and tanks. For example, a Mechanical Mixer over a heated Basin can melt one zinc ingot into **90 mB of molten zinc**. The recipe becomes available when Create is installed and the zinc ingot tag is populated.

![Tinkers' X Create](https://cdn.modrinth.com/data/3xgZFdrY/images/b71e9b23012af037d092f87059324ef34bc11a2d.png)

*Screenshot by [kipawepro](https://github.com/kipawepro), author of [Tinkers Construct (Unofficial Port)](https://github.com/kipawepro/TinkersConstruct-port-1.21.1).*

## Project origins and credits

CommunityFix has its own release cycle. It builds on three projects.

- [Tinkers’ Construct](https://github.com/SlimeKnights/TinkersConstruct) by SlimeKnights and [its contributors](https://github.com/SlimeKnights/TinkersConstruct/graphs/contributors) introduced the modular tools, materials, and smeltery systems.
- [Tinkers Construct (Unofficial Port)](https://github.com/kipawepro/TinkersConstruct-port-1.21.1) by kipawepro provided the Minecraft 1.21.1 port used as the base for this fork, starting from version **1.6.2**.
- [Modern Foundry](https://github.com/Modern-Mods/ModernFoundry) by Modern Mods (MajorBonghits) contributed code and content used in this fork, including material from version **4.1.8**.

Thanks to [Fursikr](https://github.com/kipawepro/TinkersConstruct-port-1.21.1/issues/29) for the Ukrainian translation contribution.

This fork is maintained independently of the upstream teams. Please direct CommunityFix bug reports to this repository. Include the build number, NeoForge version, steps to reproduce, and whether the issue occurs in single-player or on a dedicated server.

## License

[MIT License](LICENSE) · Copyright © 2022 SlimeKnights.
