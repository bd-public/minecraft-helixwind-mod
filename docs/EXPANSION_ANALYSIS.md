# Permanent mutations and waste-site expeditions

Design proposal for the update after 0.1.0. Version 0.1.0 already has temporary Echo effects, four heritable colony traits, a working incubation chamber, mineral cows and a Crystal Bat. The proposed expansion gives those systems a lasting reward: a character who can reach new places and a herd whose inherited abilities change how its owner plays.

## An example expedition

On a shore the player notices an overturned tank, luminous runoff and a sheep growing a wet, reed-like fleece. A Field Sampler identifies two traits in that population. Back at the lab the player can use their first sample to discover **Gillweave**. An Echo vial lets them try the effect before committing a colony and energy to a permanent unlock. With gills active, they return to the flooded chamber under the tank. It contains a second sample and a map clue to an abandoned ridge station. The gills have opened the next part of the expedition.

The player who explores the ridge first can find a membrane trait, glide down to the coast and complete the same discoveries in a different order.

## Player adaptations

| Mutation | First functional reward | Long-term payoff |
|---|---|---|
| Gillweave | Longer dives and an air reserve the player can see. | A stable second tier gives continuous underwater breathing, including after logout or death. An optional third tier improves underwater vision. |
| Rift Wings | Visible wings and controlled gliding from a height. | A second tier allows an upward wingbeat. The final tier gives sustained, steerable flight with stamina and safe gliding while it recovers. The wings free the chest equipment slot. |
| Spring Tendons | A charged jump clears a two-block ledge. | A midair second jump or controlled landing makes vertical caves practical early in progression. |
| Burrow Sense | A short pulse marks the direction of a nearby open cavern. | A later pulse distinguishes underground waste sites, giving repeat expeditions a purpose without revealing every ore block. |

Unlocks belong to the player and survive death, dimension changes and server restarts. Start with one active adaptation slot and earn a second from a different expedition. Swap known adaptations at the lab without paying the discovery cost again. Gills and wings can therefore coexist in the late game. For multiplayer, rendering and movement should follow the same server-owned state. Check chest armor, elytra, rockets and other flight providers before shipping wings.

## Mob mutations that matter

| Discoverable phenotype | What the player sees | Why bring one home? |
|---|---|---|
| Lantern Sheep | Luminous fleece grows back in bands after shearing. | Shear renewable luminous fibers for underwater lamps or wing harnesses. A cooldown and regrowth cycle set the yield. |
| Survey Bat | Distinct ear crystals and a brief pulse when it hears a hollow space. | Bring it on a cave expedition to locate a passage or an abandoned chamber. Existing Crystal Bats remain a source of amethyst. |
| Reed Cow | Visible neck frills and a preference for shallow water. | Its offspring can inherit an aquatic trait. A flooded pasture gives the breeder a second route to Gillweave research. |

Give each site a small, readable trait pool. Roll an individual's phenotype once, record it on the entity, and show a visual cue before sampling. A player can choose a parent and cross two lines. A calf or lamb has a chance to inherit a parent's trait. Sampling the same captive individual repeatedly should produce the same trait and cannot unlock new wild discoveries. Owned animals outside a site change only when their owner applies a lab adaptation.

## Radioactive waste sites

Use a fictional **Fallout Residue** block and a local exposure meter. Waste attracts unusual mobs and makes an area identifiable through blocks, sounds and small particle effects. Standing longer in waste does not silently replace a player's chosen build. The lasting reward comes from discovery and their decision at the lab.

- **Flooded Depot** at coasts and marshes supplies aquatic traits. A partially flooded entrance is accessible early. A deeper room rewards gills.
- **Fractured Relay** on a ridge supplies movement traits. The first ascent is possible with blocks or climbing gear. A high exit makes a natural first wings trial.
- **Buried Spillway** in a cave supplies sensory traits. Listen for the survey bat's pulse to find a sealed side chamber.
- Sites generate in new chunks. Give established worlds and skyblock packs an alternate route through a craftable sealed salvage crate with the same first-tier discovery pool. Advanced traits still require several distinct finds. Keep local spawns capped and avoid scanning unloaded chunks.

## The lab loop and chance

A sample identifies a candidate trait. The microscope previews the candidate and compatible colony tendencies. Tide favors aquatic adaptations, Flux favors mobility, Bloom supports recovery and Stone favors stability. An experiment can roll different initial strengths. Banking research from imperfect results gives a deterministic path to a selected unlock. A rare roll can shorten the path or produce a distinctive appearance. The existing incubation chamber and FE system can handle the first release; an additional machine can wait until it gives the player a new decision.

## Delivery order

1. **Flooded Depot + Gillweave + Lantern Sheep.** Ship one complete path from a wild encounter to a lasting player ability and an inheritable livestock benefit. Include the skyblock fallback. Verify death, reconnect, dimension travel, and state after chunk unloading.
2. **Fractured Relay + Rift Wings.** Ship gliding, powered ascent and the final flight tier together. Test a full expedition with two clients, exhausted stamina, a dimension change in flight, and integration with flight equipment.
3. **Buried Spillway + Survey Bat + cross-line breeding.** Add location clues, a second active slot, mixed herds and a reason to revisit earlier sites. Check that copied samples, shared discoveries and repeated visits obey the intended progression.

A useful playtest asks whether players use the new capability after leaving the lab. Measure how long it takes to earn the first useful mutation, how often expeditions end without any research progress, and whether wings replace every other travel option. Tune costs, site frequency and stamina from those results.
