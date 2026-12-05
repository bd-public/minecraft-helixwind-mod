# Helixwild

Breed a colony, split it between two habitats and see which traits survive. Helixwild is an evolution laboratory for Minecraft Java 26.1.2 and NeoForge 26.1.2.129. It runs on Java 25, on its own or in SMFT Eternity.

[Turkish guide](README.tr.md) · [Expansion analysis](docs/EXPANSION_ANALYSIS.md)

## Play

- On a configured development machine, open [PLAY_SMFT.cmd](PLAY_SMFT.cmd) for Eternity and AgriCraft, or [PLAY_HELIXWILD.cmd](PLAY_HELIXWILD.cmd) for the standalone mod. Both open the creative **Helixwild Field Station** using the local development player. Start a Survival world from the title screen to play from scratch.
- Import the [standalone pack](dist/Helixwild-0.1.0.mrpack) in a launcher with Modrinth pack support. The combined pack downloads its other mods from their locked sources. The local Windows launcher uses the prepared copies.
- To update an existing NeoForge installation, replace the previous release JAR with the [0.1.0 mod](dist/helixwild-26.1.2-0.1.0.jar) on the client and server. The registry namespace is `helix` across releases. Previous saves are available through Singleplayer, including the original Helix Field Station.
- New profiles start in English. Select Türkçe in Minecraft's language settings for the translation. The **Helixwild Field Atlas** is delivered on first login. Craft a replacement with a book and wheat seeds. Its contents page links to 21 pages in standalone play and 24 in SMFT.

![Helixwild Field Station](docs/images/field-station.png)

## Your first lineage

| Station | Experiment | Power |
|---|---|---|
| Protein Still | Put wheat seeds in A and sugar in B. Leave C empty. Run once to collect two Prismatic Proteins. Wheat, beetroot seeds and kelp also work. | Manual |
| Helix Loom | Put a protein in each parent slot and any catalyst in C. Compare the resulting DNA Filaments. Cross two filaments to make Gene Pools. | 400 FE for filaments, 840 FE for pools |
| Lineage Microscope | Insert a specimen in A. Read Flux, Bloom, Tide and Stone on the 0–100 scale, then take it back. | Manual |
| Incubation Core | Place a Chamber Rib on each horizontal side and plain glass immediately above. A Gene Pool and clay ball make cells. Two cells make colonies. | 960 FE for cells, 1,920 FE for colonies |
| Selection Vivarium | Seed up to three families. Supply wheat seeds or kelp. Compare populations beside water, moss, magma or amethyst. With A empty, take a specimen from the largest family. | 200 FE per ten-second epoch |
| Echo Prism | Combine a cell or colony with a catalyst and one to three glowstone dust. The finished vial lists its personal effect and duration. | 640 FE per dose |

Powered machines accept FE and store 24,000 FE. One Voltaic Pellet supplies 2,400 FE. Feed ingredients from above and collect products below. A rising redstone signal starts a batch. A power loss or missing chamber part pauses incubation.

## Beyond the first colony

- **Herds.** Use the Herd Sampler on adult cows to collect both donor roles. Combine an Ovum Sample, a Sire Sample and a colony in the loom. Incubate the Bovine Embryo with a mineral genome and a hay bale. Use the Calf Capsule on open ground. Adult mineral cows produce bucketable copper, emerald or diamond nectar. Stone reduces the milking interval. For a Diamond Genome, compress diamonds in three groups-of-ten stages for a total of 1,000 diamonds.
- **Crystal Bat.** Incubate a colony with an amethyst shard and sweet berries. Open the Crystal Chrysalis. The bat exchanges sweet berries for an amethyst shard every two to four minutes according to its inherited Stone score.
- **AgriCraft.** Cross plants on crop sticks, keeping a second seed for planting. In the loom, put a genetic seed in A and protein in B. Two Field DNA samples cost 720 FE. Growth, gain, fertility and strength map to Flux, Bloom, Tide and Stone. Each reading weights the dominant allele twice and the recessive allele once. Cross the sample with field or laboratory DNA.
- **Back to the field.** Put a seed, colony and honeycomb in the loom. For 1,600 FE, one recessive allele moves at most one step toward the colony's dominant trait. A gain pair of 6/2 can become 6/3. The seed keeps its species and other chromosomes. Read its selection tooltip and plant it on single crop sticks.

[Atlas](docs/images/field-atlas.png) · [Advancements](docs/images/field-advancements.png) · [AgriCraft chapter](docs/images/field-selection.png) · [Mineral herd](docs/images/mineral-herd.png) · [Crystal Bat](docs/images/crystal-bat.png)

## Build and release

Use Java 25 and the Gradle wrapper. `gradlew.bat build` produces the JAR. The compile-only AgriCraft dependency defaults to the local SMFT port. On a fresh checkout, download the [AgriCraft 26.1.2 port](https://github.com/bd-public/minecraft-agricraft-port/releases/tag/v26.1.2-4.0.3-alpha.2) and set `-PagriJar=/path/to/agricraft-26.1.2-4.0.3-alpha.2.jar`. AgriCraft is optional at runtime.

Run `gradlew.bat -PgameTests runGameTestServer` for standalone tests. Add `-PsmftTest` with SMFT dependencies prepared under `runs/smft-test`. The demo source set builds the field station in an isolated client. The combined client verification opens the atlas and advancement tab in that world.

Edit [en_us.json](src/main/resources/assets/helix/lang/en_us.json) for original names, UI and guide text. [tr_tr.json](src/main/resources/assets/helix/lang/tr_tr.json) contains the Turkish translation. The data generator uses stable English registry paths. Run `python -B tools/content.py` for recipes and advancements, and `python -B tools/art.py` for original art. `python -B tools/release.py` builds both packs from the local lock and sample world. Add `--install-smft` after packaging to update the prepared SMFT installation.

[Checksums](dist/SHA256SUMS.txt)
