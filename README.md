# Better Foliage Patch

Falling leaves for Better Foliage - Legacy Edition that drift with the weather, float on water and burn in lava. Ported from Fallingleaves.

[![hub](images/badges/github.png)](https://github.com/AngelicIndustries/BetterFoliagePatch/releases)
![forge](images/badges/forge.png)
[![cord](images/badges/cord.png)](https://discord.gg/xAWCqGrguG)

<!-- Not published yet
[![curse](images/badges/curse.png)](https://www.curseforge.com/minecraft/mc-mods/better-foliage-patch)
[![modrinth](images/badges/modrinth.png)](https://modrinth.com/mod/better-foliage-patch)
[![67](images/badges/67.png)](https://67minecraft.com/mod/better-foliage-patch)
[![maven](images/badges/maven.png)](https://maven.angelic.industries/#/releases/industries/angelic/betterfoliagepatch/BetterFoliagePatch)
-->

## Features

* Leaves speed up as they fall, each catches the wind at its own pace and spins up on the way down.
* Leaves float on water and drift with the current, and burn up in lava.
* Wind follows the weather: calm, windy and stormy spells, gusts and a slowly turning direction. Calm in the Nether and the End.
* Leaves fall from anywhere under a leaf block, not just its center.
* Punching leaves shakes a few loose, and leaf blocks the server removes, such as decaying leaves, burst into leaves.
* Snowflakes fall from leaves where it snows or where snow lies on top.
* Leaf rates per Better Foliage particle type or per block: needle and jungle leaves drop fewer by default.
* Every feature can be turned off in the mod's config screen. Better Foliage's own falling leaf settings still apply.
* Client side only.

## Dependencies

* [Better Foliage - Legacy Edition](https://github.com/Kynake/BetterFoliage) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/better-foliage-legacy-edition) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/better-foliage-legacy-edition) [![git](images/icons/git.png)](https://github.com/Kynake/BetterFoliage/releases) 2.0.1 or newer
* [UniMixins](https://modrinth.com/mod/unimixins) [![curse](images/icons/curse.png)](https://www.curseforge.com/minecraft/mc-mods/unimixins) [![modrinth](images/icons/modrinth.png)](https://modrinth.com/mod/unimixins/versions) [![git](images/icons/git.png)](https://github.com/LegacyModdingMC/UniMixins/releases)

## Building

`./gradlew build`

## Credits

* [Fallingleaves](https://github.com/Fourmisain/fallingleaves) by RandomMcSomethin and Fourmisain, for the leaf physics and wind
* [Better Foliage - Legacy Edition](https://github.com/Kynake/BetterFoliage) by Kynake, after octarine-noise's Better Foliage
* [GT:NH buildscript](https://github.com/GTNewHorizons/ExampleMod1.7.10)

## License

MIT, as are Fallingleaves and Better Foliage. See [LICENSE](LICENSE).
