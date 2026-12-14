# Realistic Spiders (Fabric 1.21.4)

Three anatomically structured spiders that replace "blocky" proportions with 8 jointed legs
(femur + tibia with a knee), a separate cephalothorax / head / abdomen, moving pedipalps and fangs.

| Species | Spawns | Behaviour |
|---|---|---|
| **Wolf Spider** | Overworld, dark (like monsters) | Hunts players in the dark, plus rabbits and chickens. Big pounce. |
| **Tarantula** | Desert, badlands, savanna, jungle (daytime) | Slow and defensive, attacks only when provoked. Poisonous bite. Flicks irritating hairs (Nausea) at attackers. |
| **Jumping Spider** | Plains, forests, meadows, swamp, jungle (daytime) | Tiny and curious: turns its head to watch you. Hunts silverfish and endermites, huge leaps. |

All three climb walls, are immune to webs and poison (they extend vanilla `SpiderEntity`),
have spawn eggs (Creative > Spawn Eggs) and loot tables.

## Build
Requires JDK 21.

    ./gradlew build          # jar appears in build/libs/realistic-spiders-1.0.0.jar
    ./gradlew runClient      # test in-game

Put the jar in `.minecraft/mods` together with Fabric Loader >= 0.16.10 and Fabric API 0.119.4+1.21.4.

## Tweak
* Stats, sizes, spawn weights: `SpiderSpecies.java`
* Behaviour: `entity/RealisticSpiderEntity.java`
* Shape / animation: `client/RealisticSpiderModel.java`
* Textures: `python3 tools/generate_textures.py` (or paint the PNGs by hand, layout is described in the script).
* Test in game: `/summon realspiders:tarantula`
