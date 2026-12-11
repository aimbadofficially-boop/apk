# Sources, licensing, and scope notes

Research/changes: 2026-12-11.

## Base selection

1. **PojavLauncher** — https://github.com/PojavLauncherTeam/PojavLauncher . Public README says discontinued/no longer supported. Root project is LGPL v3. Not chosen as the forward-maintained base.
2. **Amethyst-Android** — https://github.com/AngelAuraMC/Amethyst-Android . Chosen maintained Pojav-derived base. Exact inspected SHA `9423d6054115767b56de7ed0b83ed18fc1eba3c2` (2026-11-23). `LICENSE` directly read and verified GNU Lesser General Public License v3. Already contains Microsoft entitlement-aware auth, local accounts with an existing online-profile guard, renderers/mobile runtimes, profile management and Modrinth modpack infrastructure. This avoids introducing a little-reviewed fork solely for extra authentication buttons.
3. **Fold Craft Launcher** — https://github.com/FCL-Team/FoldCraftLauncher . Public project page checked and states GPL-3.0, recent release 1.3.5.1 dated 2026-12-07; it is another maintained Android launcher alternative. Its broader feature/UI stack could reduce some later implementation work, but no equivalent build/auth/performance audit was run, and no measured lightweight advantage is claimed for either project.

Amethyst was recommended for continuity with the approved lightweight Pojav-derived plan and a bounded, directly inspected patch surface, not because all alternatives were benchmarked.

## Changes and notices

This handoff changes the files listed by `ember-phase1.patch`, prepared 2026-12-11 for **Ember Launcher Phase 1**. Changed/new sources include navigation wiring/layout, signup link, an experimental low-memory settings helper/dialog, accessibility names, app display branding/theme/original vector icon, and source-only test scripts. The original copyrights, root license and upstream files are retained. New code/vector additions in this handoff are offered under GNU LGPL v3 alongside the upstream work; see included license texts. The working name/icon are not trademark-clearance claims.

This patch archive does not include the complete upstream repository, native prebuilts, mobile runtimes, Minecraft files, downloaded mods or an APK. It contains the modified source subset, a patch against the public pinned baseline, and source-check/build notes. The source overlay is for inspection; build from the complete pinned checkout.

Before distributing an APK, provide the corresponding modified source/build material and all required license notices/rights under the applicable licenses. LGPL v3 incorporates GPL v3 requirements and contains conditions for modified/combined works. Do not assume that a link to unmodified upstream alone satisfies distribution obligations. Preserve dependency notices and verify redistribution/source obligations for every bundled component. This is an engineering checklist, not a full legal audit.

Upstream README explicitly lists separately licensed OpenJDK (GPLv2 + Classpath Exception), LWJGL (BSD), renderer/native components and dependencies. Some credits/license descriptions are inconsistent or unresolved; for example Boardwalk/LWJGLX descriptions have ambiguity, and the README's terse labels are not a substitute for the underlying license files. Those require review before shipping, not a blanket 'license cleared' claim.

## Authentication boundaries

- Existing Microsoft/local-account/entitlement checks are not removed. A source check byte-compares the protected upstream account/auth implementations.
- Third-party Microsoft app/client registration and Minecraft API approval/redirect requirements remain to be checked for a distributed rebranded fork. No accounts, registrations, credentials or upstream secrets were requested or created.
- Microsoft signup uses only the official signup URL, externally; game ownership is separate from Microsoft account creation.
- **Ely.by is planned, not implemented.** Official docs: https://docs.ely.by/en/authlib-injector.html and https://docs.ely.by/en/minecraft-auth.html . Authlib-injector handles the game-side integration, not the launcher's account authorization by itself. A correct provider needs an approved/registered OAuth flow, token lifecycle/storage review, and Android/mobile-JVM agent/session/skin compatibility tests. Do not disguise a link button as a working account provider or collect plaintext passwords speculatively.

## Content/security boundaries

Upstream's `SearchModFragment` currently forces modpack mode; `ModrinthApi.installMod()` has a TODO noting only modpacks. The shortcut exposes existing behavior and does not create a new comprehensive manager. New resource/texture packs, data packs and individual mods need explicit type/model changes and separate installation paths, with profile/world selection, hash verification, dependency resolution, cancellation, path safety and rollback. All content is executable or otherwise untrusted input; do not silently install every search result or arbitrary archive entry.
