# ExoPlayer DASH Sample

[![CI](https://github.com/halilozel1903/ExoPlayerDashSample/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/ExoPlayerDashSample/actions/workflows/ci.yml)

Plays an adaptive DASH stream with ExoPlayer from Jetpack Media3 and Jetpack Compose.

A DASH stream offers the same video in several qualities. The player measures the connection and switches between them while it plays. This sample shows which one is playing and lets you pick one yourself.

## Screenshots

| Automatic quality | One quality |
| :---: | :---: |
| <img src="docs/screenshots/automatic.png" width="220" alt="Automatic quality"> | <img src="docs/screenshots/quality.png" width="220" alt="One quality"> |

The video is [Sintel](https://durian.blender.org/), an open movie by the Blender Foundation (CC BY 3.0).

## What it shows

- [`PlayerScreen`](app/src/main/java/com/halil/ozel/exoplayerdashsample/PlayerScreen.kt) creates the player when the app becomes visible, releases it when it does not, and goes on at the same position
- [`Quality`](app/src/main/java/com/halil/ozel/exoplayerdashsample/Quality.kt) reads the qualities from the manifest, and uses a `TrackSelectionOverride` to stay on one of them
- Subtitles and languages in the settings of the player
- Full screen when you turn the phone
- An error message with a button to try again

DASH needs its own library next to the player:

```kotlin
implementation("androidx.media3:media3-exoplayer:1.11.2")
implementation("androidx.media3:media3-exoplayer-dash:1.11.2")
implementation("androidx.media3:media3-ui:1.11.2")
```

After that, `MediaItem.fromUri("https://…/manifest.mpd")` is enough. The player picks the DASH media source by itself.

More about ExoPlayer, in Turkish: [ExoPlayer nedir?](https://medium.com/@halilozel1903/exoplayer-nedir-ccae84e9f115)

## Run it

Open the project in a current Android Studio and run the `app` configuration, or build it from the command line with JDK 21:

```bash
git clone https://github.com/halilozel1903/ExoPlayerDashSample.git
cd ExoPlayerDashSample
./gradlew installDebug
```

## Support

If this project helped you, you can [buy me a coffee](https://www.buymeacoffee.com/halilozel1903).

## License

MIT, see [LICENSE](LICENSE).
