# BetterPlayerKits2

Minecraft Plugin that allows you to create a variety of survival kits and put them on a GUI Inventory. Using a command, players will be able to claim these kits if they have the correct permission or even some requirements. Kits can also have a cooldown, so users can't claim them everytime.

What makes PlayerKits 2 special is its easy way to create kits, just having the items on your inventory and executing a command. You can edit kits properties by using /kit edit command, or directly through the config.

**Spigot / Paper / Purpur / Folia / CanvasMC 1.20.5+ (Java 21)**

## Fork Additions
- Folia and CanvasMC support. One jar runs on Spigot, Paper, Purpur, Folia and CanvasMC.
- `/kit layout`: each player can rearrange where kit items land, per kit. Open it with shift-click in the kit menu or the command. The original kit is never changed. Configure it under `layout_editor` in config.yml.
- Dupe fixes: claims are locked per player, cooldowns and one-time uses are saved before items are given, kit menu items can't be taken out, and spam-clicking or closing the menu can't duplicate a kit.
- Safer payments: Vault payments are checked before a paid kit is given, and unreadable requirements deny the claim.
- Cooldowns no longer reset on join, and claims wait until player data is loaded.
- `/kit edit` copies items instead of moving them, so nothing is lost while editing.
- MySQL writes run in order and are saved on shutdown. Tasks and the database pool shut down cleanly.
- Faster menus: each viewer refreshes on their own, and kit and player lookups are cached.
- Anonymous bStats metrics, on by default. Turn them off with `bstats_metrics: false` in config.yml or in the global bStats config.
- Update notices come from this repo's GitHub releases.
- Works on newer servers where the old potion API was removed, with null-safe item handling and clear errors when a config file is broken.
- `&#RRGGBB` hex colors in messages, item names and lore. Legacy and hex codes also work with `use_minimessage: true`.
- `/kit preview <kit>` with the `playerkits.command.preview` permission (granted by default).
- `/kit create <kit> [original|configurable] [effects]` saves your active potion effects as claim actions.
- `give_potion_effect: <effect>;<duration_ticks>;[amplifier]` kit action. Use `-1` for an infinite duration.
- Error actions can set `error_type` to `no_permission`, `one_time`, `cooldown`, `requirements` or `no_space` to run only for that error.
- `%kit_name%` works in preview and buy menu items and their click actions.
- `KitPreClaimEvent` lets other plugins cancel a kit claim.
- `/kit reset <kit|*> <player|*>` can reset every kit at once.
- Admins (OP or `playerkits.admin`) now get cooldowns and one-time limits like everyone else. Grant `playerkits.bypass.cooldown` or `playerkits.bypass.onetime` to skip them.
- Per-player language: each player gets messages in their Minecraft client language. See [Languages](#languages).
- Per-group kit cooldowns through permissions: `playerkits.kitcooldown.<kit>.<time>` (for example `/lp group owner permission set playerkits.kitcooldown.goblin.10m`). Time units are `s`, `m`, `h`, `d` and `w`, and a bare number means seconds. This overrides the kit's config cooldown, and if several match, the lowest wins.

(Credits for the PlayerKits2 issues behind these: [VoidCraftSrv](https://github.com/VoidCraftSrv), [alzxmpic](https://github.com/alzxmpic), [SoyFrozed](https://github.com/SoyFrozed), [Tobiczek](https://github.com/Tobiczek), [josegoust](https://github.com/josegoust), [LegendaryElm327](https://github.com/LegendaryElm327), [couleurm](https://github.com/couleurm), [rudde0](https://github.com/rudde0), [FireWolff273](https://github.com/FireWolff273))

## Languages
Messages follow each player's Minecraft client language. Bundled files are saved to `plugins/BetterPlayerKits2/lang/` on first start:

| Code | Language | Code | Language |
|------|----------|------|----------|
| `en` | English | `pl` | Polish |
| `es` | Spanish | `ru` | Russian |
| `fr` | French | `tr` | Turkish |
| `de` | German | `zh_cn` | Chinese (Simplified) |
| `pt_br` | Portuguese (Brazil) | `ja` | Japanese |
| `it` | Italian | `ko` | Korean |
| `nl` | Dutch | | |

- `per_player_language: true` in config.yml turns it on (default). Set `false` to send everyone the same messages.
- `default_language` picks the file used for the console and for clients with no matching file, for example `"es"`. Empty means `messages.yml`.
- A client locale like `es_mx` uses `es_mx.yml` if it exists, otherwise `es.yml`.
- Add a language by dropping a new `<locale>.yml` in `lang/` and running `/kit reload`. Missing keys fall back to `messages.yml`.

## Credits
- [Ajneb97](https://github.com/Ajneb97), original author of [PlayerKits2](https://github.com/Ajneb97/PlayerKits2).
- [FireWolff273](https://github.com/FireWolff273), per-player language idea from [PlayerKits2 issue #71](https://github.com/Ajneb97/PlayerKits2/issues/71).
- Translations: es, fr, de, pt_br, it, nl, pl, ru, tr, zh_cn, ja and ko by [infectedwarelol](https://github.com/infectedwarelol). Corrections welcome through pull requests.

## Download Links
- [GitHub Releases](https://github.com/infectedwarelol/BetterPlayerKits2/releases)
- [SpigotMC](https://www.spigotmc.org/resources/playerkits-2-fully-configurable-kits-1-8-26-2.112616/)
- [Modrinth](https://modrinth.com/plugin/playerkits-2) (Soon)


## Other Links
- [Wiki](https://ajneb97.gitbook.io/playerkits-2)
- [bStats](https://bstats.org/plugin/bukkit/BetterPlayerKits2/35897)
- [Support me on Ko-fi](https://ko-fi.com/ajneb97)
