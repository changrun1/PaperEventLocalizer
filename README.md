# PaperEventLocalizer

[繁體中文文件](docs/README_zh_TW.md)

PaperEventLocalizer translates dynamic Minecraft event content before forwarding it through the official EssentialsX Discord API. It fixes the common case where Discord wrappers are localized but death messages, advancement titles, and kick reasons remain in English.

The plugin downloads the matching language file from Mojang's official asset CDN, verifies its SHA-1 hash, and caches it locally. Mojang language assets are not redistributed in this repository or release JAR.

## Features

- Translates Paper Adventure components recursively, including nested entity and item names.
- Forwards localized deaths, advancements, and kicks through custom EssentialsX Discord message types.
- Uses the language file matching the running Minecraft version.
- Falls back safely for custom datapack advancements and unknown translation keys.
- Supports configurable exact aliases for literal kick reasons.
- Includes `/pel status`, `/pel reload`, and `/pel test` diagnostics.

## Requirements

- Paper 26.1.2 or newer
- Java 25 or newer
- EssentialsX Discord 2.21.2 or newer
- Internet access on first launch for Mojang assets (subsequent launches use the cache)

## Installation

1. Put `PaperEventLocalizer-<version>.jar` in the server's `plugins/` directory.
2. Change the `message-types` section of `plugins/EssentialsDiscord/config.yml`:

   ```yaml
   message-types:
     death: none
     advancement: none
     kick: none

     localized-death: primary
     localized-advancement: primary
     localized-kick: staff
   ```

   Disabling the three built-in routes prevents duplicate English notifications. Change `primary` and `staff` to channel keys from your EssentialsX Discord configuration.
3. Restart the server. Paper plugins and EssentialsX Discord message types cannot be installed safely with `/reload`.
4. Run `pel status` from the console. It should report the locale and translation count.
5. Run `pel test` to send clearly marked test messages to the configured Discord channels.

If EssentialsX Discord config is generated from a template or secret manager, edit that source template instead of the generated runtime file.

## Configuration

The default locale is Traditional Chinese (`zh_tw`). See [`config.yml`](src/main/resources/config.yml) for message templates, download timeout, and kick-reason aliases.

Available placeholders:

| Template | Placeholders |
| --- | --- |
| `messages.death` | `{deathmessage}` |
| `messages.advancement` | `{displayname}`, `{advancement}` |
| `messages.kick` | `{displayname}`, `{reason}` |

Commands require `papereventlocalizer.admin` and default to server operators.

## How it works

1. Resolve the running Minecraft version through Paper.
2. Read Mojang's version manifest and asset index.
3. Download `minecraft/lang/<locale>.json` from the content-addressed asset CDN.
4. Verify the payload against the SHA-1 declared by Mojang and cache it by Minecraft version.
5. Render translatable Adventure components with Minecraft's indexed `%1$s` formatting.
6. Send localized messages through registered EssentialsX Discord message types.

The plugin does not modify the in-game death or advancement message. Only its Discord output is replaced.

## Build and test

```shell
./gradlew clean test shadowJar
```

The release JAR is written to `build/libs/`.

## Limitations

- Free-form administrator kick text cannot be machine-translated; exact aliases can be added in `config.yml`.
- Custom datapacks may use literal titles. These are preserved as authored.
- A newly released Minecraft version must appear in Mojang's version manifest before its language file can be fetched.

## License and trademarks

PaperEventLocalizer source code is licensed under the MIT License. Minecraft language files are downloaded at runtime from Mojang and are not covered by this project's license. This project is not affiliated with Mojang Studios, Microsoft, PaperMC, or EssentialsX.
