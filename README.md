# BoothLab

A photo booth for Sony cameras with PlayMemories Camera Apps (PMCA). Pick a frame, strike a pose through the countdown, and the camera makes a print: a single photo, a four-photo strip or a 2×2 grid. Decorate your own frames on the camera, or bring them from a computer. Installs with [Sony Open PMCA](https://github.com/OpenPMCA/Sony-Open-PMCA).

Package `org.openpmca.boothlab` · version 0.2.0 · Android API 10.

![Shelf](docs/shelf.png)
![Strip](docs/strip.png)

## Frames

Ten come with the app, each composed for the print rather than scattered with clip art: Classic, Mochi Picnic, Strawberry Milk, Film Strip, Neon Night, Sleepy Clouds, Piyo Garden, Retro 70s, Tako Party and Gold. Photos sit on white mats or under washi tape, and on the cute frames BoothLab's characters sit on the caption band, leaning on the last photo. Everything is drawn at the print's own size, so it stays sharp.

![Mochi Picnic](docs/print-mochi.png)
![Tako Party](docs/print-party.png)

The characters are BoothLab's own, drawn for it: Mochi the rice-cake bunny, Kuma the bear cub, Tama the patched cat, Piyo the chick and Tako the octopus. Characters from films, anime or shows are not included, as they belong to their owners; to shoot with one, draw or bring your own frame (below).

**Make your own** on the camera: start from any frame, add up to 16 stickers, move, size, turn and recolour them, and choose a caption. Stickers are the five characters, strawberries, cherries, a bow, a daisy, a heart, a star, a sparkle, two speech bubbles and washi tape, each with a white die-cut edge and a soft shadow like a real sticker sheet. Your frames sit on the shelf with the others, to shoot, edit or delete.

![Decorate](docs/decorate.png)

## Shooting

Five seconds before the first photo and three before each next, with a pose to try. The corner shows the whole print and which photo is next. Picture review is off while shooting.

![Countdown](docs/countdown.png)

Then the print slides out. It is saved as a JPEG on the card in `BOOTHLAB/PRINTS`, apart from the camera's own photos, which stay in `DCIM` as usual. **Play** or the Prints tile shows them.

![Print](docs/print.png)

## Bring your own frames

A frame is a PNG with see-through holes where the photos go:

| Layout | Size | Photos |
|---|---|---|
| Single | 1500 × 1000 | 1 |
| Grid | 1500 × 1000 | 4 |
| Strip | 500 × 1500 | 4 |

BoothLab writes blank templates with the holes cut out to `BOOTHLAB/TEMPLATES` on the card the first time it runs. Draw on one in any editor, keep the holes clear, export as PNG, and get it to the camera one of three ways:

1. **Sony Open PMCA**: the Frames page copies PNGs to the card with the camera in USB Mass Storage mode, and can send them over Wi-Fi.
2. **Wi-Fi**: open the Add frames tile. The camera joins its saved network and shows an address; open it in a browser on the same network and upload. Press centre for the camera's Wi-Fi settings if it has no network yet.
3. **Card reader**: copy PNGs to `BOOTHLAB/FRAMES`.

Frames that do not match a layout's shape are refused. The upload page only runs while the Wi-Fi screen is open.

![Wi-Fi](docs/wifi.png)
![Template](docs/template-single.png)

## Keys

| Key | Shelf | Decorate | Placing a sticker |
|---|---|---|---|
| Left, right | Frame | Tab | Move |
| Up, down | Layout | Item | Move |
| Dials | Frame | | Size (front, wheel), turn (rear) |
| Centre or shutter | Shoot, or shoot, edit, delete | Choose | Next colour |
| Delete | | | Remove |
| Play | Prints | | Next sticker |
| MENU | Exit | Back | Put it down |

## Install

```bash
python3 build.py
```

Set the camera to **USB Connection → MTP**, open **Applications** in Sony Open PMCA, choose `build/boothlab-0.2.0.apk` and install. Or install BoothLab from the OpenPMCA section of the app list.

## Develop

```bash
./test.sh     # host tests, including the upload page over a real socket
./render.sh   # screens and templates to build/shots, and the launcher icon
```

`build.py` needs a JDK 17 and Android build-tools plus the API 10 `android.jar`. By default it uses the ones in an [Open-PMCA-Tweak-Framework](https://github.com/OpenPMCA/Open-PMCA-Tweak-Framework) checkout next to this folder; set `ANDROID_BUILD_TOOLS` and `ANDROID_PLATFORM_JAR` otherwise. Sony's classes are reached by reflection, so none are needed to build.

## Credits and licence

MIT, see `LICENSE`. The Sony camera API as documented by [OpenMemories Framework](https://github.com/ma1co/OpenMemories-Framework) by ma1co; Wi-Fi on the camera as used in [pmcaFilesystemServer](https://github.com/schnatterer/pmcaFilesystemServer) by schnatterer. No code of theirs is included.

BoothLab is independent and is not affiliated with or endorsed by Sony.
