# Changelog

## 1.0.1-beta

### Changed

- Applied 50% smoothing to item sprites, gate surfaces and components, red alloy wire, and all 16 insulated wire colors in both signal states. Texture dimensions, transparency, and circuit layouts are unchanged.

## 1.0.0-beta.4

### Added

- Redstone Transmitter and Redstone Receiver carry analog signals from 0 to 15 across any distance in the same dimension.
- Each transmitter reserves the first free channel from 0 to 255 and supports multiple receivers. Placement stops with a chat message when all channels are occupied.
- Right-click a transmitter with a receiver in hand to pair it. Alternatively, in Normal mode, Shift + right-click the transmitter with the screwdriver, then Shift + right-click a placed receiver. Shift + right-click in the air clears only the screwdriver's stored channel.
- Craft a linked receiver by itself in any slot to remove its frequency. The receiver keeps its custom name.
- Linked receivers and screwdrivers with a copied frequency show the channel in their item tooltips. The One Probe shows it on linked receivers and on transmitters from their first pairing until removal.
- Press C by default to switch between Normal and Dismantle modes. The screwdriver tooltip shows the current mode and key binding, and the texture changes in Dismantle mode.
- In Dismantle mode, right-click a wire or gate to remove it. It drops as an item in Survival and disappears in Creative.
- Unloading a transmitter's chunk preserves its channel and last signal. Breaking the transmitter turns its receivers off and frees the channel.
- Added distinct crafting recipes, wireless wave patterns and English and Brazilian Portuguese names for both circuits. Short torches sit in the upper-left corner of the transmitter and lower-left corner of the receiver, two pixels from each adjacent edge.

### Changed

- The screwdriver no longer wears out. In Normal mode, right-click either wireless gate to rotate it without changing its frequency.

### Verification

- All 100 automated tests passed, including wireless rotation, torch placement and unlinking receivers in 1x1, 2x2 and 3x3 grids. The build also passed Java 8 bytecode verification.

## 1.0.0-beta.3

### Added

- Right-click a wire end or side with the screwdriver to disconnect that direction. Click it again to reconnect.
- Direction locks are saved with the wire and persist across world reloads.
- Screwdriver control covers wire-to-wire connections, gates and vanilla redstone.

### Fixed

- Adjusted overlapping faces at insulated wire bends for all 16 colors.

### Compatibility

- A single JAR targets Forge 1.12.2 with Java 8 and Cleanroom with Java 25.
- Cleanroom is optional. Standard Forge users need no additional mods.

### Verification

- Added connection tests covering straight, internal and corner contacts on all six faces.
- Gradle build, tests and Java 8 bytecode verification passed for the beta.3 JAR.

## 1.0.0-beta.2

- Fixed wire connections to modded redstone sources that provide power without declaring a Forge connection.
- Verified Red Alloy Wire and Insulated Wire with RS Gauges 1.2.8, including signal changes and output to repeaters.

## 1.0.0-beta.1

- First beta release with 14 logic gates, Red Alloy Wire and 16 colors of Insulated Wire.
- Includes standalone placement, gate configuration and vanilla redstone integration.
