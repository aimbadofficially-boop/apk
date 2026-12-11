# Phase 1 UI outline — not a rendered app screenshot

Working brand: **Ember Launcher**. Charcoal background; warm amber accent; simple original vector ember icon. Existing upstream controls, profile selection, account bar and layout style remain.

```text
[ Selected account / account menu       ] [Settings/Home icon]

[ Wiki                                  ] [ Discord       ]
[ Content                 ][ Accounts    ][ Settings      ]
  Content: browse or import modpacks.
  Individual mods and packs are planned.

[ Custom controls                                         ]
[ Install .jar                                            ]
[ Share logs                                              ]
[ Open game folder                                        ]
  Ember Launcher · based on Amethyst / PojavLauncher.
  Independent project, not affiliated with Mojang/Microsoft.

[ Selected game profile                              ][edit]
[                         PLAY                            ]
```

The menu scrolls; profile selector and Play remain in their existing bottom area. The new shortcut buttons have minimum 48 dp height. The account header is constrained before the settings icon to prevent text overlap. The settings/home and edit icons have accessible names.

- **Content:** opens the existing guarded modpack browse/import screen. It is not yet the full four-kind content manager.
- **Accounts:** opens saved account dropdown; with no accounts, goes directly to existing add-account choices. Add-account screen has existing Microsoft/local choices plus an official Microsoft signup browser link.
- **Settings → Video:** an explicit A50 starter-settings confirmation and restore action. No automatic change at startup and no forced renderer.

This is a modest source-level navigation/theme change, not a new four-tab architecture. No Android rendering or device review has happened yet. Larger navigation/visual changes should be shown for approval first.
