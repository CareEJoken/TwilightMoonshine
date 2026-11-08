# CurseForge Release Materials — The Twilight Moonshine 1.0.1 (MC 26.1.2)

本项目自己的发布物料箱。`CURSEFORGE_PROJECT_DESCRIPTION`（下一节）可直接整段粘贴到
CurseForge 项目页的 Description 编辑器（支持 Markdown）。

---

## 1. 可粘贴的项目描述

````markdown
# The Twilight Moonshine

An addon for **Twilight Forest** by CareEJoken. Separate downloads are available for Minecraft **1.21.1** and **26.1.2** (NeoForge).

> 中文说明：暮色森林附属模组：月兔与月光、月光私酿与月石建材、蘑菇塔与任务岛、新药水与秘密配方，以及夕阳甲虫乐队。请按游戏版本选择文件；26.1.2 版需暮色森林 4.9.3850。

## What does it do?

**Moon Rabbits & the Moon**
- Moon rabbits with ambient/hurt/death/jump sounds, a sneeze mechanic, and grow-by-feeding (with its own advancement).
- A moon rabbit trophy for your base.
- The Moonshine potion: 8 minutes of Fire Resistance + Water Breathing + Night Vision. Hand a moon rabbit three distinct potions (Twilight / Glowing / Resistance) and it trades you one.

**Brewing & Alchemy**
- New potions: Resistance (3 tiers), Glowing (base + long), Twilight.
- **Twilight Embrace**: while it lasts, twilight animals follow you and hostile mobs stand down.
- Secret pages that unlock hidden recipes (moon rabbit sneezes, luring animals, glowing trails).
- New crafting chain: moon stone shards → moon stone bricks → full moon stone building family (block/stairs/slab/wall), plus twilight plant extract, twilight glow essence, and twilight alloy powder.
- Potion arrows: any potion + 8 arrows = 8 effect arrows.

**Twilight Forest Adjustments**
- **Mushroom Tower** and **Quest Island** generation re-enabled (commented out in TF 4.8).
- The Mushroom Tower is shown on the magic map with a custom decoration and works with `/locate`.
- Rebalanced twilight daylight colors.
- 7 new advancements, including "Embrace Day" and "The Sunset Beetle Band".

## Requirements

| Minecraft | Loader | Required Twilight Forest | Java |
|---|---|---|---|
| 1.21.1 | NeoForge 21.1.x | 4.8+ for 1.21.1 | 21 |
| 26.1.2 | NeoForge 26.1.2.112+ | 4.9.3850 to before 4.10, for 26.1.2 | 25 |

This addon requires the official [Twilight Forest](https://www.curseforge.com/minecraft/mc-mods/the-twilight-forest) mod; it is not bundled.

## Installation

1. Install matching Minecraft, NeoForge and Twilight Forest versions from the table.
2. For Minecraft 26.1.2, drop `twilightmoonshine-26.1.2-1.0.1.jar` into your `mods` folder on both client and server. Keep using the separate 1.21.1 file for old instances.
3. Launch and enjoy.

## Credits

Inspired by and built alongside the Twilight Forest mod by Team Twilight. Twilight Forest is licensed under LGPLv3; Twilight Moonshine is licensed under MIT.

## Support

Found a bug or have an idea? Leave a comment on this project page.
````

## 2. 项目设置要点（建项时）

| 字段 | 值 |
|---|---|
| 项目名称 | The Twilight Moonshine |
| 游戏 | Minecraft |
| 项目类型 | Mod |
| 分类 | Addons → Twilight Forest（若列表里没有就选 Addons/Adventure and RPG,并在描述里写清是 TF 附属） |
| 图标 | `pack.png`（512×512，位于 src/main/resources，可直接使用） |
| 版本号 | 1.0.1（与 gradle.properties 的 `mod_version` 一致） |

## 3. 上传文件步骤（重要）

1. 在已有项目的 **Files → Upload File** 上传 `D:\twilight forest\TwilightMoonshine\build\libs\twilightmoonshine-26.1.2-1.0.1.jar`，不必为新版新建项目，不上传测试模组或暮色依赖 jar。
2. 游戏版本只选 **26.1.2**；Mod Loader 只选 **NeoForge**。文件名设为 `The Twilight Moonshine 1.0.1 - MC 26.1.2 (NeoForge)`；建议发布类型 **Beta**，完成实际游戏与多人验收后再改为 Release。
3. **依赖标记（关键）**：在 Upload 页面的 **Dependencies** 区域搜索 *Twilight Forest*，将其标记为 **Required**。这样玩家缺 TF 时 CurseForge 会自动提示并一键安装。
4. 发布前用 **Edit / Review** 检查：许可证 MIT；changelog 贴 `CHANGELOG.md` 的 1.0.1 一节。保留现有 1.21.1 下载，不要把本 jar 同时标为 1.21.1、Fabric 或 Quilt。
5. 发布为 Public 后，项目页 Get URL → 已写入 `neoforge.mods.toml` 的 `displayURL` 字段（NeoForge 21.1 起为 `displayURL`，显示在游戏内模组列表界面；Forge 老式 `[mods.<modid>.links]` 子树在 NeoForge 21.1 已不支持）。

## 4. 截图清单（CurseForge 新项目要求 ≥3 张，建议 5-8 张）

游戏内 F2 截图（建议 1920×1080 或更大，避免压缩模糊），从这几个里挑：

1. 月兔在月光下的暮色森林（傍晚/夜晚效果最佳，突出"月光"主题）
2. 月光私酿酒瓶特写（手持或物品展示框）
3. 月石建筑家族搭的建筑（砖块+楼梯+台阶+墙的组合）
4. **蘑菇塔**在地图上的魔法地图显示（打开地图界面截图）
5. 蘑菇塔实景全景
6. 任务岛实景全景
7. 妖精之眼/荧光引路的秘密配方探索场景（荧光药水或挖开秘密页）
8. 夕阳甲虫乐队进度达成画面（三只甲虫 + 唱机共鸣）

## 5. 分支维护与验证

`1.21.1` 保留旧版与已提交的蘑菇塔装饰修改；`26.1.2` 放新版源码、资源与构建配置。修改和构建都在仓库根目录进行；切换分支后执行 `clean build`，使用对应 Java 版本。

服务端集成检查覆盖月兔生成、投喂膨胀与命中箱、存档往返、药水交换、战利品奖励、私酿效果、秘密配方存档、药箭合成与配方书、进度加载、蘑菇塔子结构/梯子/装饰生成、任务岛 schematic 放置与结构片存档。

客户端启动烟雾检查通过：资源重载、全部 15 个物品模型烘焙、旋转战利品模型注册，以及月兔模型动画初始化。

自动测试是烟雾/集成检查，不等同于完整游戏验收。发布前还需实际检查月兔动画、战利品摆放/佩戴、药水颜色、暮色光照与月亮、甲虫乐队、地图与真实新地形生成，以及多人同步。建议先发布 Beta。
