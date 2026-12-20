# Special Trident (Fabric 1.21.11)

Adds `/specialtrident [player]`. It gives a normal-looking trident with Riptide III that
works on land, in the air, anywhere. Ordinary tridents behave exactly as in vanilla
(Riptide only in water or rain).

## Install / LAN use
Put the jar and Fabric API in the **host's** `mods` folder. Open the world to LAN with cheats
on (or be an op). Other players join with a plain vanilla client; they download nothing.

## How it is marked
The trident carries a hidden `custom_data` flag `{special_trident:true}`. There is no custom
name or lore, so it is indistinguishable from a regular Riptide III trident except for how it behaves.

## Build the jar
Requires JDK 21.

    ./gradlew build          # Windows: gradlew.bat build

The jar is `build/libs/specialtrident-1.0.0.jar` (not the `-sources` one).

No JDK? Push this folder to a GitHub repo; the included Actions workflow builds it and
attaches the jar as a downloadable artifact on the run page.
