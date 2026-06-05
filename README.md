# Ultimate Custom Crosshair

A **client-side Fabric mod** for Minecraft that replaces the vanilla crosshair with a fully customizable, pixel-perfect alternative. Design your own crosshair on a 15×15 grid, choose from 30+ built-in presets, and tune color, scale, and opacity — all in-game without restarting.

---

## ✨ Features

- **Pixel Grid Editor** — Paint any crosshair you want on a 15×15 grid, one pixel at a time
- **30+ Built-in Presets** — Dot, cross, circle, T-shape, sniper, and many more
- **Color Picker** — Full RGB sliders with live preview
- **Scale & Opacity** — Resize from 0.5× to 3× and set any transparency level
- **Enable / Disable Toggle** — Switch back to the vanilla crosshair at any time
- **Persistent Config** — Your settings survive restarts (saved to `config/ultimatecustomcrosshair.json`)
- **ModMenu Integration** — Open the editor directly from the Mods screen
- **Keybind** — Default `G` to open the editor from anywhere in-game

---

## 🎮 Compatibility

| Minecraft | Fabric Loader | Fabric API | ModMenu |
|-----------|--------------|------------|---------|
| 1.21.9    | ≥ 0.17.2     | 0.133.14   | 16.x    |
| 1.21.10   | ≥ 0.17.2     | 0.136.x    | 16.x    |
| 1.21.11   | ≥ 0.18.1     | 0.141.x    | 17.x    |

> **Note:** This mod is client-side only. It works on any server.

---

## 📦 Installation

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for your Minecraft version
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) and put it in your `mods/` folder
3. Drop the `ultimatecustomcrosshair-*.jar` into your `mods/` folder
4. Launch the game — press **G** to open the crosshair editor

---

## 🛠 Usage

### Opening the Editor
- Press **G** (rebindable under Options → Controls → Custom Crosshair)
- Or via **ModMenu** → click the config button next to this mod

### Creator Tab
Click any cell in the 15×15 grid to toggle that pixel on or off. A red dot marks the true center of the grid.

### Presets Tab
Scroll through 30+ ready-made crosshairs and click to apply one instantly. You can still tweak it in the Creator tab afterwards.

### Settings Tab
Drag the RGB sliders to pick a color, then adjust **Scale** (0.5×–3×) and **Opacity** (0–100%).

### Saving
Click **Save** to write your changes and apply them in-game immediately. **Cancel** discards all changes since you opened the editor. The **✓ Enabled / ✗ Disabled** toggle in the top-right corner lets you revert to the vanilla crosshair without losing your custom design.

---

## 🙏 Credits

- **geturplugins** — original author
- [FabricMC](https://fabricmc.net/) — modding toolchain
- [TerraformersMC/ModMenu](https://github.com/TerraformersMC/ModMenu) — mod configuration integration
