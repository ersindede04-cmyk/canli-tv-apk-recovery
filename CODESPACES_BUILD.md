# UMUT TV – Codespaces Android build

This branch includes a Codespaces devcontainer with Java 17, Gradle 8.9,
Android SDK Platform 35 and Build Tools 35.0.0.

## Create the Codespace

Open this branch in GitHub Codespaces:

https://codespaces.new/ersindede04-cmyk/canli-tv-apk-recovery/tree/feature/tivimate-interface-redesign

Choose the default machine size. Wait until the container setup completes.
The first setup downloads the Android command-line tools, SDK packages and Gradle.

## Build

Open Terminal in the browser-based VS Code and run:

```bash
bash scripts/build-apk.sh
```

The script builds and verifies package `com.canlitv.independent`,
versionCode `77`, versionName `1.8.53`.

## Get the APK on the phone

After a successful build, open the Explorer in Codespaces and find:

`dist/UMUT-TV-debug-APK-v1.8.53-code77.apk`

Use the file context menu to download it to the Android phone. The source archive
is also placed in `dist/`.

Do not install until the APK has been verified. This script does not claim
physical-device testing; test on the Android TV Box and tablet after installation.
