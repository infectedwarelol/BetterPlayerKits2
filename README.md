# BetterPlayerKits2

Minecraft Plugin that allows you to create a variety of survival kits and put them on a GUI Inventory. Using a command, players will be able to claim these kits if they have the correct permission or even some requirements. Kits can also have a cooldown, so users can't claim them everytime.

What makes PlayerKits 2 special is its easy way to create kits, just having the items on your inventory and executing a command. You can edit kits properties by using /kit edit command, or directly through the config.

New feature, /kit layout.
**Spigot / Folia / Paper 1.8.9+**

## Fork Additions
- `&#RRGGBB` hex colors in messages, item names and lore. Legacy and hex codes also work with `use_minimessage: true`.
- `/kit preview <kit>` with the `playerkits.command.preview` permission (granted by default).
- `/kit create <kit> [original|configurable] [effects]` saves your active potion effects as claim actions.
- `give_potion_effect: <effect>;<duration_ticks>;[amplifier]` kit action. Use `-1` for an infinite duration.
- Error actions can set `error_type` to `no_permission`, `one_time`, `cooldown`, `requirements` or `no_space` to run only for that error.
- `%kit_name%` works in preview and buy menu items and their click actions.
- `KitPreClaimEvent` lets other plugins cancel a kit claim.

(Credits for the PlayerKits2 issues behind these: [VoidCraftSrv](https://github.com/VoidCraftSrv), [alzxmpic](https://github.com/alzxmpic), [SoyFrozed](https://github.com/SoyFrozed), [Tobiczek](https://github.com/Tobiczek), [josegoust](https://github.com/josegoust), [LegendaryElm327](https://github.com/LegendaryElm327), [couleurm](https://github.com/couleurm), [rudde0](https://github.com/rudde0))

## Download Links
- [GitHub Releases](https://github.com/infectedwarelol/BetterPlayerKits2/releases)
- [SpigotMC](https://www.spigotmc.org/resources/playerkits-2-fully-configurable-kits-1-8-26-2.112616/)
- [Modrinth](https://modrinth.com/plugin/playerkits-2)


## Other Links
- [Wiki](https://ajneb97.gitbook.io/playerkits-2)
- [bStats](https://bstats.org/plugin/bukkit/PlayerKits%202/19795)
- [Support me on Ko-fi](https://ko-fi.com/ajneb97)
