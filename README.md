# # Ember Launcher — Phase 1 source patch

**Status: UNCOMPILED Android source. Not an APK, not a completed launcher, not performance-tested.**

Prepared 2026-12-11. Ember Launcher is a working name chosen under the user's branding delegation; no trademark clearance is claimed. This patch modifies Amethyst-Android; it is not an official Minecraft, Mojang, Microsoft, Amethyst, or Pojav release.

## What changed

- Lightweight Content / Accounts / Settings shortcuts on the existing Play screen; the existing pinned Play button, profile selector, controls, and original links remain.
- Content opens the existing guarded modpack browse/import flow. Individual mod/resource-pack/data-pack management is **not yet implemented**.
- Accounts opens existing saved accounts or the existing add-account flow when none exist. Existing local-account/ownership requirements remain unchanged.
- Microsoft signup opens `https://signup.live.com/` in the external browser; sign-in, entitlement checks and credential/token handling remain upstream's.
- Opt-in **experimental** A50 starter settings under Settings → Video: 50% render resolution and a 936 MiB Java heap on a 64-bit, 3 GB-class device (696 MiB for 32-bit; lower policy caps for very-low-memory devices). Includes explicit confirmation and a restore action. No renderer, runtime, mods, game/world files, or in-game options are automatically changed. These are untested starting values, not measured optimizations.
- Ember Launcher (Dev) debug display label, Ember Launcher release label, original lightweight vector ember icon, charcoal palette and warm amber accent. A dark amber button fill retains computed white-text contrast of 5.59:1.
- Visible upstream credit/disclaimer and improved labels for icon-only buttons. App ID, namespace, provider IDs, permissions and signing setup are intentionally unchanged.

## Exact upstream baseline

- Repository: https://github.com/AngelAuraMC/Amethyst-Android
- Branch inspected: `v3_openjdk`
- Commit: `9423d6054115767b56de7ed0b83ed18fc1eba3c2`
- Commit timestamp: 2026-11-23 18:39:22 -0800
- Root LICENSE verified as GNU LGPL v3. Preserve all upstream notices and dependency licenses. See `docs/LICENSES-AND-SCOPE.md`.

`ember-phase1.patch` contains all changed/new source files and reproducible source-check scripts. `source-overlay/` is the same modified source subset for inspection; it is **not** a standalone full repository.

## Apply to the pinned baseline

Linux/macOS example (use a path without spaces):

```sh
git clone https://github.com/AngelAuraMC/Amethyst-Android.git EmberLauncher
cd EmberLauncher
git checkout --detach 9423d6054115767b56de7ed0b83ed18fc1eba3c2
git submodule update --init --recursive
# Replace /path/to/ember-phase1 with this unpacked handoff folder.
sh /path/to/ember-phase1/apply.sh
./a50-tests/run.sh
```

`apply.sh` checks the exact baseline, tracked worktree/index cleanliness, and patch applicability. It does not publish anything or build an APK. The source checks need JDK 21, Python 3, curl, sha256sum and internet access to fetch a pinned-checksum JavaParser jar on first use.

## Build route and present blocker

A bounded **unmodified baseline** build preflight ran here:

```sh
./gradlew --version
./gradlew --no-daemon --max-workers=2 :app_pojavlauncher:assembleDebug
```

JDK 21 and Gradle 9.6.1 ran successfully. Android Gradle Plugin 9.3.1 configured, then `assembleDebug` failed after 30 seconds: **SDK location not found**. No Android SDK or NDK has been installed in this environment. Only about 6 GB disk remained after the bounded preflight; this is not evidence that a full build is impossible, but native tooling/build caches still require deliberate provisioning. No patched Android build was attempted, and no APK exists.

Before expanding the feature patch, establish a working baseline APK build on a configured PC or approved CI/build environment. See `docs/BUILD-AND-DEVICE-PLAN.md` for prerequisites, runtime assets, exact intended command and device acceptance checks. No repository, CI workflow, account or release has been created remotely.

## Checks actually run

- Exact wrapper `--version`: passed (JDK 21, Gradle 9.6.1).
- Nine JVM assertions for starter-value policy: passed; pure Java helper compiled targeting Java 8.
- JavaParser syntax check of five modified/new application Java sources: passed. This is **not** Android compilation or symbol/resource resolution.
- Eleven changed/new XML files parsed; new string references and per-file IDs checked.
- Static shortcut/layout wiring, no-account path, and ownership-guard patterns checked.
- Six protected upstream auth/account/utility source files byte-matched the pinned baseline.
- Build/manifest changes statically checked to be branding-only, without app-ID/permission/provider changes.
- `git diff --check`: passed.
- Patch application on a clean archive of the exact baseline, followed by the same source checks: see final evidence log.

**Not run:** Android resource compilation, patched app compilation, screen rendering, live login/signup, modpack installation, backup/restore on Android, Minecraft launch, renderer selection, thermal/battery/FPS/RAM measurements. The folder `evidence/` contains the actual preflight/check output.

## Next deliverables, not included yet

1. Working baseline + patched debug APK build and phone smoke test; verify ABI and GPU/driver support.
2. Instance-aware Modrinth client: compatible game-version/loader filters, primary file choice, dependency handling, pagination, cancellation and error states.
3. Safe local install/remove/enable/disable for mods and resource packs; world-scoped data packs; staged downloads, hash verification, path containment and rollback. Keep untrusted archives out of arbitrary paths.
4. Versioned 1.20.1/Fabric low-memory profile, Java 17 mobile runtime, performance-mod compatibility manifest and renderer-specific validation. Do not force Sodium or shaders.
5. Ely.by account-provider implementation after OAuth registration/flow and Android authlib-injector compatibility are verified; no password form or token handling has been added speculatively.
6. Only after real screen preview/device feedback: consider fuller Play / Content / Accounts / Settings navigation. Current source patch is a small shortcut addition, not a redesigned four-tab app.
