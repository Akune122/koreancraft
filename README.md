![KoreanCraft](docs/images/banners/title.png)

Learn Korean while you play Minecraft. The game stays in English, but the names of blocks, items and creatures appear in Hangul, with the English hidden until you hold a key. Everything you mine, collect or meet becomes a word in your collection.

![Looking at a crafting table, before and while holding Left Alt](docs/images/look.png)

## Requirements

| | Version |
| --- | --- |
| Minecraft Java Edition | 26.2 |
| Fabric Loader | 0.19.3 or newer |
| Fabric API | any version for 26.2 |

The mod runs on the client. It is made for singleplayer and has only been tested there.

## Controls

| Key | What it does |
| --- | --- |
| Left Alt (hold) | Shows the English |
| K | Opens My Words, Progress and Hangul |

Both can be changed in the key binds. The collection is saved in `config/koreancraft/words.json` and shared by all worlds.

## Screenshots

| My Words | Progress | Hangul |
| --- | --- | --- |
| ![My Words](docs/images/my_words.png) | ![Progress](docs/images/progress.png) | ![Hangul](docs/images/hangul.png) |

## Building

You need JDK 25.

```
./gradlew build
```

The mod is written to `build/libs`. Use `./gradlew runClient` to start a test game.

## Korean content

Names come from Minecraft's own Korean language file, which the mod reads while the game runs. The lessons (`HangulLessons.java`) and the romanization rules (`Romanizer.java`) were written for this mod. If you find a mistake, please open an issue.

## License

[MIT](LICENSE)

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.
