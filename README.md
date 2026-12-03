# AutoMove

Hands-free walking and sprinting in Minecraft

Forked from [emonadeo/autorun](https://github.com/emonadeo/autorun)

## Installation

You can download the AutoMove mod on [GitHub](https://github.com/minijun09/minecraft-automove/releases).

See <https://docs.fabricmc.net/players/installing-mods> on how to install mods.

### Dependencies

Install these mods alongside AutoMove.

- [Fabric API](https://modrinth.com/mod/fabric-api) **required**
- [Mod Menu](https://modrinth.com/mod/modmenu) **optional**
- [Cloth Config API](https://modrinth.com/mod/cloth-config) **optional**

> [!IMPORTANT]
> If you install Mod Menu you **must** also install Cloth Config API.
> Otherwise the game will crash if you try to configure AutoMove.

### Cross-version support

When a new Minecraft update drops, most of the times this mod “just works”.
For example `automove-mc1.21.2-v1.1.0-fork1.jar` also works in 1.21.3 and 1.21.4.

Consider `mc1.21.2` in the tag as the minimum Minecraft version. Check the [AutoMove releases](https://github.com/minijun09/minecraft-automove/releases) for supported Minecraft versions.

If you cannot find a compatible version it's worth trying out the latest version of AutoMove. In the best case it just works. In the worst case Minecraft crashes when you try to launch it.

In that case please create a [GitHub Issue](https://github.com/minijun09/minecraft-automove/issues/new) and I will either update the version compatibility chart or release a new version if needed.

## Usage

Press <kbd>V</kbd> to toggle AutoMove.
If you hold a specific direction during activation, it will in that direction.
You can also hit the sprint key to sprint while auto-walking.

This keybind can be customized in the controls options.

Existing `autorun.properties` settings are imported into `automove.properties` when AutoMove first starts.

> [!NOTE]
> The default key is <kbd>V</kbd> on every branch.
> Existing keybindings can be changed in the controls options.

## Disclaimer

Almost all localization is AI-generated. If you see any translation errors or
inaccuracies please report them in the related issue on GitHub: <https://github.com/minijun09/minecraft-automove/issues/>

This is the **ONLY** part of the mod that was created with AI assistance. Everything
else was either written by hand or in the case of third-party contributions (PRs)
manually reviewed.

## FAQ

### Do I need to install AutoMove on the server?

**No.** In fact you should **not** install it on the server.
This is a **client-side only** mod and should only be installed on the client.
