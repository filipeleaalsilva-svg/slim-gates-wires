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

| Side source | Supplies input? | Condition |
| --- | --- | --- |
| Red Alloy Wire | Yes | Connected, 255 internal equals 15. |
| Insulated Wire | Yes | Connected, any color. |
| Vanilla repeater | Yes | Output faces the side, level 15. |
| Vanilla comparator | Yes | Output faces the side, at its output level. |
| Lever | Yes | On and supplying power toward the side. |
| Button | Yes | Pressed and supplying power toward the side. |
| Pressure plate | Yes | On a valid support and supplying power toward the side. |
| Redstone block | Yes | Directly adjacent, level 15. |
| Redstone torch | Yes | Lit and supplying power toward the side. |
| Redstone dust | Yes | Adjacent dust level. |
| Stone weakly powered from behind | No | Indirect side reading returns zero. |

## Compatibility and performance

Connects to vanilla lamps, pistons, comparators and repeaters. Project Red builds cannot be read or converted. Microblocks and parts from other mods cannot share the block.

Idle gates incur no per-tick work. Many lamps changing together can cause vanilla lighting spikes. A lighting engine such as Alfheim or Pulsar may reduce them. Check compatibility with your version.

## Operators and limitations

Use `/slimgates signal`, `/slimgates stats` and `/slimgates set <field> <value>`. For diagnostics, start the JVM with `-Dslimgates.debug=true`. Detailed logging is off by default. The Sequencer follows world time and stays constant when the day cycle is frozen.

## Credits and license

This is an independent, unofficial project with no affiliation to Project Red or its authors. Derived logic, geometry, textures and OBJ models credit MrTJP, ChickenBones and covers1624 under MIT. Original code uses MIT. See [LICENSE](LICENSE), [LICENSE-ProjectRed.md](LICENSE-ProjectRed.md) and [NOTICE](NOTICE.md).

[Repository](https://github.com/filipeleaalsilva-svg/slim-gates-wires)
