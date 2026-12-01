# Pet Rock Mod

A cute Fabric mod for Minecraft 1.21.1 that adds a pet rock companion!

## Features

- **Follows you faithfully** - Spawns from the Pet Rock item and follows you around
- **Mood system** - Happy, neutral, sad, or hungry based on hunger level
- **Eats gravel** - Automatically finds and eats gravel blocks on the ground to heal and reduce hunger
- **Feed by hand** - Right-click with gravel to heal +25 hunger and make it happy
- **Sit command** - Sneak + right-click empty hand to toggle sitting
- **Renamable** - Use a name tag to give it a custom name
- **Particle effects** - Hearts when happy, bubbles when hungry
- **Sound effects** - Purrs when happy, hisses when hungry, cute stone sounds

## Building

```bash
# Generate gradle wrapper (one-time)
gradle wrapper --gradle-version 8.10

# Build the mod
./gradlew build

# Run development client
./gradlew runClient
```

## Installation

1. Install Fabric Loader for Minecraft 1.21.1
2. Place the built JAR from `build/libs/` in your `mods` folder
3. Requires Fabric API

## Usage

1. Craft or obtain a **Pet Rock** (creative tab or `/give @s petrock:pet_rock`)
2. Right-click to spawn your pet rock companion
3. Feed it gravel to keep it happy and healthy
4. It will follow you, sit on command, and eat gravel from the ground!

## Controls

| Action | Control |
|--------|---------|
| Spawn pet rock | Right-click with Pet Rock item |
| Feed gravel | Right-click pet with gravel |
| Toggle sit | Sneak + right-click empty hand |
| Rename | Use name tag on pet |

## License

MIT