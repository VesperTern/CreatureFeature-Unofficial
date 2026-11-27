Unofficial NeoForge port of Creature Feature by AtiredDev and Team Galena. This repo holds the jar patches, not a full source tree.

Version 1.2.4-port.2 stops DetritusEntity.birth from calling lookAt when there is no target. DetritusBirthPatch.java makes that change with ASM 9.11.

To apply it, run `java -cp asm-9.11.jar DetritusBirthPatch.java <in DetritusEntity.class> <out>`, put the new class back in the port.1-recipefix jar and set the version in META-INF/neoforge.mods.toml.
