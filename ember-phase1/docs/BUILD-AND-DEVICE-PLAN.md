# Build and device acceptance plan

## Choose a build route before expanding features

Recommended next checkpoint: a provisioned Linux/Android Studio machine or user-authorized CI environment that can first build the pinned upstream baseline and then this small patch. A local attempt may be feasible after deliberate SDK/NDK provisioning; the current missing SDK is a tooling blocker, not proof of an unbuildable codebase. Do not infer that a prebuilt upstream APK contains these changes.

No public fork, workflow run, release, account, or publishing action was performed. Any remote repository creation/build route needs the user's approval and the appropriate service connection/access.

## Required environment from pinned source

- JDK 21 (matches upstream CI); wrapper downloads Gradle 9.6.1.
- Android Gradle Plugin 9.3.1 from the pinned Gradle build files.
- Android SDK platform 37 (`compileSdk = 37`), SDK build tools required by that AGP, SDK licenses accepted, and `ANDROID_HOME` set or `local.properties` with `sdk.dir=...`.
- NDK `27.3.13750724` (includes native build toolchain); native build uses ndk-build.
- Recursive submodules: the actual gitlinks at this baseline include `MioLibPatcher` and `androidnsbypass`. The `.gitmodules` file also has stale/other listed paths; use the pinned tree, not assumptions from names alone.
- Maven/Google/JitPack network access; checked-in native AARs/JARs are also used. Do not replace them with random downloads.
- Substantial free disk for SDK, NDK, Gradle caches, native outputs, runtimes and APKs. ~6 GB remains in the current sandbox after the initial preflight; no full capacity estimate or successful full build is claimed.

Example provisioning step on a machine with Android command-line tools installed:

```sh
export JAVA_HOME=/path/to/jdk-21
export ANDROID_HOME=/path/to/android-sdk
sdkmanager --sdk_root="$ANDROID_HOME" --licenses
sdkmanager --sdk_root="$ANDROID_HOME" 'platforms;android-37' 'ndk;27.3.13750724'
# Install the build-tools version requested by AGP as necessary.
```

The commands above describe the intended environment; SDK/NDK provisioning has not been executed here.

## Runtime assets are separate from the host JDK

The Linux JDK used to compile the app is **not** the Android Java runtime used by Minecraft.

Upstream CI fetches `jre8-pojav` from `AngelAuraMC/angelauramc-openjdk-build`, workflow `build.yml`, branch `buildjre8`, into `app_pojavlauncher/src/main/assets/components/jre`. The README's quick-build description and the workflow differ in how explicit this is. Inspect the pinned `.github/workflows/android.yml` and `AsyncAssetManager` before calling any APK usable. That startup code expects the JRE8 binpack `version`, `universal.tar.xz` and architecture-specific `bin-*.tar.xz` files. Do not create empty placeholders.

For the target Minecraft **1.20.1**, arrange a compatible Android/mobile **Java 17** runtime as well. Upstream provides runtime download/import code, including public release URLs under `AngelAuraMC/angelauramc-openjdk-build`; availability, checksums, architecture and first-run behavior have not been tested. The CI's JRE17 block is currently commented out. Record exact runtime artifact versions/hashes before a reproducible distributable build.

## Baseline and patched build commands

Follow README's exact checkout/submodule procedure. On a fully provisioned environment with runtime assets:

```sh
./scripts/languagelist_updater.sh
./gradlew --no-daemon --max-workers=2 :app_pojavlauncher:assembleDebug
# Expected output if successful:
# app_pojavlauncher/build/outputs/apk/debug/app_pojavlauncher-debug.apk
```

Build the clean baseline once before applying the patch; archive the baseline build log. Then apply this patch, run `./a50-tests/run.sh`, repeat the build and archive the APK SHA-256 and log. Do not use `assembleRelease` and upstream signing credentials. The production release configuration refers to upstream keystores/environment secrets; an independently owned signing key and reviewed distribution identity are separate release work.

**Current result:** baseline wrapper version passed, baseline assembleDebug stopped at missing SDK after 30 seconds. No patched assembleDebug has run and no expected output file has been produced.

## Installation and identity cautions

This first patch deliberately preserves `org.angelauramc.amethyst.debug` for debug and the original release application ID. It is not side-by-side safe with the corresponding upstream build. Never overwrite the user's existing game data merely to test it: back up instances/worlds/settings, use a test profile/device, and check package/signing identity first. Before distribution, select a fork-owned application ID/provider authorities and review OAuth redirect/client requirements, migration and update signing. A public debug key is not a production security identity.

## Phone checks before performance claims

Phone reported: itel A50 / A667LP, Android 14, Unisoc T603, 3 GB physical + 3 GB expansion, 720×1612. Expansion is not additional physical RAM. ABI/GPU/driver compatibility remain unverified.

1. Capture ABI list, physical-memory report, graphics vendor/renderer and GLES/Vulkan version from a trusted on-device diagnostic or launcher log. ADB if available: `adb shell getprop ro.product.cpu.abilist`; do not request passwords or tokens in logs.
2. Install a backed-up debug build safely; verify label/icon, readable layout, Play/profile area pinned and shortcut row reachable at phone scale. Try rotation and Android font scaling.
3. Verify Accounts with zero/one/multiple saved accounts; Microsoft signup uses official external browser; sign-in refresh/error/logout and local-account guard remain correct. Redact tokens from logs. No live auth has been tested.
4. Confirm Content guards for no owned account, browse/import navigation, Back/Home and canceled/failed installs. Verify modpack profile creation returns to the correct screen. Resource/data packs are not in Phase 1.
5. Apply starter settings, confirm heap/resolution changes only, repeat Apply without losing original backup, then restore after manual changes; verify cancellation and app restart. Values apply globally except where upstream per-profile settings override them.
6. Verify Java 17 + Minecraft 1.20.1/Fabric on one clean small world. Start with 4-chunk render distance, 4 simulation chunks, Fast graphics, clouds/shaders off, modest frame cap and low particle settings. These in-game values are a test proposal, **not automatically written by this patch**.
7. Test available renderer(s) independently; do not force Sodium. Only add version/loader-compatible mods after a clean renderer baseline. Candidate non-renderer improvements such as FerriteCore/Lithium require exact-version and mobile compatibility checks before inclusion.
8. Compare same world/path/settings for sustained session stability, warm-up, frame times, memory pressure, temperature and battery drain. Report crashes and limitations alongside results; no FPS guarantee.
