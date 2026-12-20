# Slim Gates & Wires

**English** | [Português](README.pt-BR.md)

An independent circuit mod for Minecraft 1.12.2.
It includes 14 gates and two wire types for compact builds.
It runs without additional content mods.

## REQUIREMENTS

**Minecraft 1.12.2, Cleanroom 0.6.x and Java 25.** Tested on Cleanroom 0.6.13-alpha.
Standard Forge and Java 8 are unsupported.

## Installation

Place the distribution JAR in the client and server mods folders. Keep one version installed.

## Features

| Gate | Function |
| --- | --- |
| OR | Turns on when any enabled input is on. |
| NOR | Inverts the OR output. |
| NOT | Inverts its input across enabled outputs. |
| AND | Turns on when all enabled inputs are on. |
| NAND | Inverts the AND output. |
| Pulse Former | Emits a two-tick pulse on a rising edge. |
| Repeater | Delays a signal by 2–256 ticks. |
| RS Latch | Stores a state controlled by set and reset inputs. |
| Toggle Latch | Toggles on a rising edge or manual click. |
| Randomizer | Randomizes its output when triggered. |
| Timer | Emits periodic pulses at a configurable interval. |
| Sequencer | Cycles outputs according to world time. |
| Counter | Increments and decrements a configurable count. |
| Comparator | Compares analog inputs or subtracts the higher side input. |

- Red Alloy Wire connects circuits and bridges colors.
- Insulated Wire comes in 16 colors that keep circuits separate.

## How to use

Place parts on solid supports on all six faces. Break one face to remove only that part. Use the Screwdriver to rotate gates and sneak while using it to configure them. Click the Repeater without the tool to set its delay. Click Timer, Sequencer or Counter to open its settings screen.

Bridge different insulated colors with Red Alloy Wire. Comparator reads A from the rear and B from the stronger side. Sneak with the Screwdriver to switch comparison and subtraction.

## Comparator side sources

| Source | Condition |
| --- | --- |
| Red Alloy Wire / Insulated Wire | Supplies signal when active and connected or facing the side |
| Repeater / Comparator | Supplies signal when active and connected or facing the side |
| Lever / button / pressure plate | Supplies signal when active and connected or facing the side |
| Redstone block / torch / dust | Supplies signal when active and connected or facing the side |
| Stone powered weakly from behind | No side input |

## Recipes

Dots denote empty slots. Numbers in brackets are Minecraft metadata.

| Result | Recipe |
| --- | --- |
| red_ingot | Smelt red_iron_compound |
| plate ×2 | Smelt stone |
| anode ×3 | ·r··/·rrr·/·PPP — r=redstone, P=plate |
| cathode | t·/·P — t=redstone_torch, P=plate |
| conductive_plate | r·/·P — r=redstone, P=plate |
| AND Gate | ACA·/·CCC·/·PWP — A=anode, C=cathode, P=plate, W=conductive_plate |
| Comparator Gate | WCW·/·QWQ·/·PWP — W=conductive_plate, C=cathode, Q=gemQuartz, P=plate |
| Counter Gate | PCP·/·WWT·/·PCP — P=plate, C=cathode, W=conductive_plate, T=pointer |
| NAND Gate | AAA·/·CCC·/·PWP — A=anode, C=cathode, P=plate, W=conductive_plate |
| NOR Gate | PAP·/·WCW·/·PWP — P=plate, A=anode, W=conductive_plate, C=cathode |
| NOT Gate | PCP·/·CAC·/·PWP — P=plate, C=cathode, A=anode, W=conductive_plate |
| OR Gate | PCP·/·WCW·/·PWP — P=plate, C=cathode, W=conductive_plate |
| Pulse Former Gate | ACA·/·CAC·/·WWP — A=anode, C=cathode, W=conductive_plate, P=plate |
| Randomizer Gate | PEP·/·WWW·/·EWE — P=plate, E=glowstone_dust, W=conductive_plate (glowstone dust replaces the chip) |
| Repeater Gate | PCA·/·ACP·/·PWP — P=plate, C=cathode, A=anode, W=conductive_plate |
| RS Latch Gate | ACW·/·WPW·/·WCA — A=anode, C=cathode, W=conductive_plate, P=plate |
| Sequencer Gate | PCP·/·CTC·/·PCP — P=plate, C=cathode, T=pointer |
| Timer Gate | ACA·/·WTW·/·PWP — A=anode, C=cathode, W=conductive_plate, T=pointer, P=plate |
| Toggle Latch Gate | CPP·/·WLW·/·CPP — C=cathode, P=plate, W=conductive_plate, L=lever |
| insulated_black [15] ×12 | lRl·/·lRl·/·lRl — l=wool [15], R=red_ingot |
| insulated_black_recolor [15] | any insulated wire + dye [0] |
| insulated_blue [11] ×12 | lRl·/·lRl·/·lRl — l=wool [11], R=red_ingot |
| insulated_blue_recolor [11] | any insulated wire + dye [4] |
| insulated_brown [12] ×12 | lRl·/·lRl·/·lRl — l=wool [12], R=red_ingot |
| insulated_brown_recolor [12] | any insulated wire + dye [3] |
| insulated_cyan [9] ×12 | lRl·/·lRl·/·lRl — l=wool [9], R=red_ingot |
| insulated_cyan_recolor [9] | any insulated wire + dye [6] |
| insulated_gray [7] ×12 | lRl·/·lRl·/·lRl — l=wool [7], R=red_ingot |
| insulated_gray_recolor [7] | any insulated wire + dye [8] |
| insulated_green [13] ×12 | lRl·/·lRl·/·lRl — l=wool [13], R=red_ingot |
| insulated_green_recolor [13] | any insulated wire + dye [2] |
| insulated_light_blue [3] ×12 | lRl·/·lRl·/·lRl — l=wool [3], R=red_ingot |
| insulated_light_blue_recolor [3] | any insulated wire + dye [12] |
| insulated_light_gray [8] ×12 | lRl·/·lRl·/·lRl — l=wool [8], R=red_ingot |
| insulated_light_gray_recolor [8] | any insulated wire + dye [7] |
| insulated_lime [5] ×12 | lRl·/·lRl·/·lRl — l=wool [5], R=red_ingot |
| insulated_lime_recolor [5] | any insulated wire + dye [10] |
| insulated_magenta [2] ×12 | lRl·/·lRl·/·lRl — l=wool [2], R=red_ingot |
| insulated_magenta_recolor [2] | any insulated wire + dye [13] |
| insulated_orange [1] ×12 | lRl·/·lRl·/·lRl — l=wool [1], R=red_ingot |
| insulated_orange_recolor [1] | any insulated wire + dye [14] |
| insulated_pink [6] ×12 | lRl·/·lRl·/·lRl — l=wool [6], R=red_ingot |
| insulated_pink_recolor [6] | any insulated wire + dye [9] |
| insulated_purple [10] ×12 | lRl·/·lRl·/·lRl — l=wool [10], R=red_ingot |
| insulated_purple_recolor [10] | any insulated wire + dye [5] |
| insulated_red [14] ×12 | lRl·/·lRl·/·lRl — l=wool [14], R=red_ingot |
| insulated_red_recolor [14] | any insulated wire + dye [1] |
| insulated_white [0] ×12 | lRl·/·lRl·/·lRl — l=wool [0], R=red_ingot |
| insulated_white_recolor [0] | any insulated wire + dye [15] |
| insulated_yellow [4] ×12 | lRl·/·lRl·/·lRl — l=wool [4], R=red_ingot |
| insulated_yellow_recolor [4] | any insulated wire + dye [11] |
| pointer | s·/·t·/·P — s=stone, t=redstone_torch, P=plate |
| red_alloy_wire ×12 | r·/·r·/·r — r=red_ingot |
| red_iron_compound | rrr·/·rir·/·rrr — r=redstone, i=iron_ingot |
| screwdriver | i···/··ib·/··bi — i=iron_ingot, b=dye [4] |

## Compatibility and performance

Connects to vanilla lamps, pistons, comparators and repeaters. Project Red builds cannot be read or converted. Microblocks and parts from other mods cannot share the block.

Idle gates incur no per-tick work. Many lamps changing together can cause vanilla lighting spikes. A lighting engine such as Alfheim or Pulsar may reduce them. Check compatibility with your version.

## Operators and limitations

Use `/slimgates signal`, `/slimgates stats` and `/slimgates set <field> <value>`. For diagnostics, start the JVM with `-Dslimgates.debug=true`. Detailed logging is off by default. The Sequencer follows world time and stays constant when the day cycle is frozen.

## Credits and license

This is an independent, unofficial project with no affiliation to Project Red or its authors. Derived logic, geometry, textures and OBJ models credit MrTJP, ChickenBones and covers1624 under MIT. Original code uses MIT. See [LICENSE](LICENSE), [LICENSE-ProjectRed.md](LICENSE-ProjectRed.md) and [NOTICE](NOTICE.md).

[Repository](https://github.com/filipeleaalsilva-svg/slim-gates-wires)
