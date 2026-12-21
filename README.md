# Slim Gates & Wires

**English** | [Português](README.pt-BR.md)

SlimGates is an independent, unofficial project with no affiliation to Project Red or its authors. It brings together wires and basic circuits for Minecraft 1.12.2, with a focus on performance, simplicity and compact builds.

SlimGates uses its own face-based part system. Wires and gates can occupy the six faces of a block without requiring ForgeMultipart or other content mods.

The textures and models are reused under the MIT license, with credit to the original Project Red authors.

## REQUIREMENTS

**Minecraft 1.12.2 and Forge 14.23.5 with Java 8**, or **Cleanroom 0.6.x with Java 25**. The same JAR targets Java 8 in both environments. Cleanroom is optional. Full in-game validation of the compatibility build is pending.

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
| Redstone Transmitter | Sends an analog signal on a frequency within the same dimension. |
| Redstone Receiver | Receives the signal from its linked frequency. |

- Red Alloy Wire connects circuits and bridges colors.
- Insulated Wire comes in 16 colors that keep circuits separate.

## Wireless redstone

Each transmitter reserves the first free frequency from 0 to 255 in its dimension. The last signal from 0 to 15 persists while its chunk is unloaded. Breaking the transmitter turns receivers off and frees the frequency.

Right-click either wireless gate with the Screwdriver in Normal mode to rotate it. To link, Shift + right-click the transmitter, then Shift + right-click the receiver. Shift + right-click in the air clears the copied frequency. You can also right-click the transmitter while holding a Receiver.

To unlink a Receiver, place it alone in any crafting slot and take the result. It keeps its custom name.

## Compatibility and performance

Connects to vanilla lamps, pistons, comparators and repeaters. Wire connections were also tested with RS Gauges 1.2.8. Project Red builds cannot be read or converted. Microblocks and parts from other mods cannot share the block.

Idle gates incur no per-tick work. Many lamps changing together can cause vanilla lighting spikes. A lighting engine such as Alfheim or Pulsar may reduce them. Check compatibility with your version.

## Operators and limitations

Use `/slimgates signal`, `/slimgates stats` and `/slimgates set <field> <value>`. For diagnostics, start the JVM with `-Dslimgates.debug=true`. Detailed logging is off by default. The Sequencer follows world time and stays constant when the day cycle is frozen.

## Credits and license

This is an independent, unofficial project with no affiliation to Project Red or its authors. Derived logic, geometry, textures and OBJ models credit MrTJP, ChickenBones and covers1624 under MIT. Original code uses MIT. See [LICENSE](LICENSE), [LICENSE-ProjectRed.md](LICENSE-ProjectRed.md) and [NOTICE](NOTICE.md).

[Repository](https://github.com/filipeleaalsilva-svg/slim-gates-wires)
