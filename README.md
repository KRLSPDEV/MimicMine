# MIMICMINE

MIMICMINE is a client-side Fabric mod for Minecraft Java Edition. Recreate block sounds with your microphone and use your own voice as the sound for that block.

## Features

- Click a block to open the voice interface.
- Hear the original block sound.
- Record your own voice imitation.
- Preview your recording before saving it.
- Use your saved voice recording when that block is broken.
- Simple Voice Chat integration for microphone capture.
- Per-block voice profiles with local persistent storage (restart persistence is being tested).

## Compatibility

- Minecraft Java Edition 1.21.11
- Fabric
- Java 21
- Fabric API
- Simple Voice Chat for voice capture integration

## Project status

This is a development build. The core record, preview, save, and block-break playback flow has been tested on an Android launcher. Persistent profile recovery after a full game restart still needs a device test before public release.

## Build

Use the Gradle wrapper:

```sh
./gradlew build
```

The built mod JAR is created in `build/libs/`.

## License

MIT
