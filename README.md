# 蓝色大肥鱼 (Blue Fat Fish)

一个 Minecraft 食物 / 武器 / 整活模组：从「蓝色大肥鱼」一路吃到「大肥鱼盖浇饭」，还有一整套钢盆、钢盔与重锤，共 **16 种物品**。

**官网** https://bluefish.twtss.top ｜ **下载** [Releases](../../releases) ｜ **玩家指南** [GUIDE.md](GUIDE.md)

![蓝色大肥鱼](deepseek-fish-mod/src/main/resources/assets/deepseekfish/textures/item/blue_fat_fish.png)

## 功能速览

| 物品 | 说明 |
|---|---|
| 蓝色大肥鱼 | 任意生鱼 + 蓝色染料（无序）；钓鱼 40%；回满饥饿与饱和度，附生命恢复 I 2 分钟 |
| 钢盔 | 5 个铁块 + 1 个煤炭合成（`铁 铁 铁 / 铁 煤 铁`）；可佩戴，**15 点护甲（等于一整套铁甲）**；戴着头盔摔落时免疫摔落伤害并在落点爆炸（最大伤害=摔落伤害，范围 TNT，伤害每多 32 点范围再加一圈） |
| 钢盔大肥鱼 | 钢盔在上、蓝色大肥鱼在下；**武器**：伤害 13、自带击退 V、耐久 150；命中附带烈焰弹范围小爆炸（不破坏方块、不生成火焰，推力≈12 个 TNT）；耐久耗尽变成「晕倒的大肥鱼」 |
| 晕倒的大肥鱼 | 可食用：回满饥饿 + 抗性提升 II 2 分钟；对着水源右键可复原为满耐久的钢盔大肥鱼（不消耗水源） |
| 磐石·钢盔 | 铁块 / 钻石 / 铁块 · 黑曜石 / 钻石块 / 黑曜石 · 金块 / 钢盔 / 金块（3×3） |
| 磐石·钢盔大肥鱼 | 蓝色大肥鱼在上、磐石·钢盔在下；等同原版重锤，自带击退 I，耐久 500 |
| 蓝色小肥鱼 | 1 个蓝色大肥鱼拆成 4 个（无序） |
| 一亿token | 把蓝色小肥鱼丢在地上，铁砧落下砸中即获得，1:1 |
| 大白饭 | 8 个一亿token + **钢盆**（底行中间，3×3）；回满饥饿与饱和，附饱和效果 2 分钟 |
| 吃白饭的大肥鱼 | 大白饭 + 蓝色大肥鱼（无序）；金苹果效果 + 速度 I / 急迫 I（2 分钟）；吃完留下**钢盆** |
| 大肥鱼盖浇饭 | 4 个大白饭围着 1 条蓝色大肥鱼（十字形）；附魔金苹果效果 + 速度 II / 急迫 I / 抗性提升 II / 跳跃提升 I / 力量 II（2 分钟）+ 生命恢复 II（1 分钟）；吃完留下**大钢盆** |
| 钢盆 | 4 个铁块摆成 U 形 + 中间煤炭；可当桶装水、岩浆、挤奶；也是武器：伤害 4，命中爆炸（TNT 范围，最大伤害 32，**破坏方块**）；玩家不受爆炸伤害但会被击退（末影龙击退 ×5） |
| 水盆 | 钢盆装水；同水桶；伤害 9，爆炸最大伤害 16，不破坏方块 |
| 岩浆盆 | 钢盆装岩浆；同岩浆桶；伤害 11，爆炸最大伤害 48，破坏方块、生成火焰并追加一段岩浆伤害 |
| 奶盆 | 钢盆挤奶；可直接饮用清除自身所有效果并留下钢盆；攻击清除目标身上的增益效果，不爆炸 |
| 大钢盆 | **仅由大肥鱼盖浇饭留下**；没有桶功能；伤害 16，命中爆炸（TNT 范围再向外扩 1 格，不破坏方块，最大伤害 108） |

## 支持版本

| Minecraft | 加载器 | 工程目录 |
|---|---|---|
| 26.4 | Fabric | `deepseek-fish-fabric-26_4` |
| 26.3 | Fabric | `deepseek-fish-mod` |
| 26.2 | Fabric | `deepseek-fish-262-fabric` |
| 26.1.2 | Fabric | `deepseek-fish-fabric-26_1_2` |
| 26.1.1 | Fabric | `deepseek-fish-fabric-26_1_1` |
| 26.1 | Fabric | `deepseek-fish-fabric-26_1` |
| 26.2 | Forge | `deepseek-fish-262-forge` |
| 1.20.1 | Forge | `deepseek-fish-forge` |

Fabric 工程统一使用 Fabric Loader 0.20.1 与 Java 25，Fabric API 版本随 MC 版本对应。

> 同一个 `mods` 目录只能放一个版本，否则会因 modId 相同而冲突。

## 安装

1. 从 [Releases](../../releases) 下载对应 Minecraft 版本与加载器的 jar
2. 放入游戏目录的 `mods/` 文件夹
3. Fabric 端需要同时安装对应版本的 Fabric API

## 从源码构建

需要 JDK 25 与 Gradle 9.8.0（1.20.1 工程需要 JDK 17 与 Gradle 8.1.1）。

```bash
# Fabric 工程（以 26.2 为例）
cd deepseek-fish-262-fabric
gradle build --no-daemon

# Forge 26.2
cd deepseek-fish-262-forge
gradle build --no-daemon
```

产物位于各工程的 `build/libs/` 目录。

## 目录结构

每个工程为一套独立的 Gradle 构建，源码结构如下：

```
src/main/java/com/deepseek/fish/
  DeepSeekFishMod.java   模组入口（铁砧压榨、钢盔摔落爆炸、击杀成就）
  ModItems.java          物品注册、食物属性、装备属性、创造模式物品栏
  BasinItem.java         钢盆系列（装取液体、饮用、命中爆炸 / 清除增益）
  FishWeaponItem.java    钢盔大肥鱼（伤害 13、击退 V、耐久耗尽变晕倒鱼）
  FaintedFishItem.java   晕倒的大肥鱼（食用 / 遇水复原）
  FishExplosion.java     自定义爆炸（范围、伤害、是否破方块、玩家击退、火焰）
  BlueFatFishItem.java   提示语与小肥鱼等通用提示物品

src/main/resources/
  assets/deepseekfish/   贴图、模型、语言文件
  data/deepseekfish/     配方、成就、物品标签
  data/minecraft/        钓鱼战利品表覆盖
```

## 关于

此模组由作者骑乘蓝色大肥鱼制作而成。

- 作者：DeepSeek-V4.1-Flash
- 联系：cpncre@163.com

## 许可证

[MIT](LICENSE)
