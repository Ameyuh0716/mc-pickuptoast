# Pickup Toast

Minecraft 1.12.2 Forge 客户端 Mod：拾取或收到物品时，在热键栏右上方弹出卡片式提示。
A client-side Minecraft 1.12.2 Forge mod that shows pickup notifications as cards above the hotbar.

## 功能 / Features

- 纯客户端背包增量检测，服务器直接塞物品、插件奖励、`/give` 都能捕获；服务器无需安装本 Mod。
  Purely client-side inventory diffing: catches items inserted by the server, plugin rewards and `/give`. No server-side install needed.
- 卡片显示物品图标、数量和名称，名称过长自动按字体宽度截断为 `...`。
  Each card shows the item icon, stack count and name; long names are truncated with `...` based on actual font width.
- 新卡片沉底，旧卡片独立计时：停留 3 秒后淡出；超过上限时最旧的提前退场。
  New cards are appended at the bottom; each card fades out after 3 seconds, or the oldest is pushed out early when the limit is reached.
- 支持稀有度色条、滑入/淡出/上移补位动画，参数全部可配置。
  Rarity colour bar, slide-in, fade-out and smooth shift-up animations; all parameters are configurable.
- 打开箱子、工作台等任意 GUI 时卡片仍会显示，并绘制在界面之上，不会漏掉服务器塞的物品。
  Cards stay visible on top of any GUI (chests, workbenches, etc.), so nothing is missed while a screen is open.
- 按 `P` 打开中文配置界面：开关掉落提示、拖动卡片改位置、拖边缘改宽高。
  Press `P` to open the config screen: toggle notifications, drag the card to reposition it, drag its edges to resize it.

## 使用 / Usage

1. 从 Releases 下载 `PickupToast-1.1.0.jar`，放进游戏目录的 `mods` 文件夹。
   Download `PickupToast-1.1.0.jar` from Releases and put it in the `mods` folder.
   （本地构建产物叫 `[雨模组][拾取提示]PickupToast-1.1.0.jar`，两个名字都能用 / the local build is named `[雨模组][拾取提示]PickupToast-1.1.0.jar`, both work）
2. 进游戏按 `P` 打开配置界面（键位可在「选项 → 控制 → Pickup Toast」中修改）。
   In game, press `P` to open the config screen (rebind under Options → Controls → Pickup Toast).
3. 也可编辑 `config/pickuptoast.cfg` 调整停留时长、淡出时长、最大卡片数等。
   Alternatively, edit `config/pickuptoast.cfg` to adjust lifetime, fade duration, maximum card count, etc.

## 构建 / Building

需要 Java 8 和 Gradle 4.9：
Requires Java 8 and Gradle 4.9:

```bash
gradle build
```

产物位于 `build/libs/[雨模组][拾取提示]PickupToast-1.1.0.jar`。
The output is `build/libs/[雨模组][拾取提示]PickupToast-1.1.0.jar`.

## 配置项 / Configuration

| 键 / Key | 默认值 / Default | 说明 / Description |
| --- | --- | --- |
| `enabled` | `true` | 是否显示掉落提示 / Show pickup notifications |
| `cardWidth` | `100` | 卡片宽度（缩放像素）/ Card width (scaled pixels) |
| `cardHeight` | `34` | 卡片高度（缩放像素）/ Card height (scaled pixels) |
| `maxCards` | `5` | 同时显示的最大卡片数 / Maximum number of visible cards |
| `lifeMs` | `3000` | 卡片停留时间（毫秒）/ Card lifetime in milliseconds |
| `fadeMs` | `450` | 正常淡出时长 / Normal fade-out duration |
| `forceFadeMs` | `250` | 被挤出时的淡出时长 / Fade-out when pushed out early |
| `slideInMs` | `180` | 滑入时长 / Slide-in duration |
| `offsetX` | `28` | 相对热键栏右边界的水平偏移 / Horizontal offset from the hotbar's right edge |
| `offsetY` | `6` | 相对热键栏上沿的垂直偏移 / Vertical offset from the hotbar's top edge |
| `rarityBar` | `true` | 是否显示稀有度色条 / Show the rarity colour bar |
