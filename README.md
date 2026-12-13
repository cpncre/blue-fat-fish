# 蓝色大肥鱼 (Blue Fat Fish)

一个 Minecraft 食物模组：从「蓝色大肥鱼」一路吃到「磐石·钢盔大肥鱼」，共 8 种物品。吃鱼回满饥饿与饱和度，还能把大肥鱼拆小、用铁砧压榨成 token，最后做成大白饭。

**官网** https://bluefish.twtss.top ｜ **下载** [Releases](../../releases) ｜ **玩家指南** [GUIDE.md](GUIDE.md)

![蓝色大肥鱼](deepseek-fish-mod/src/main/resources/assets/deepseekfish/textures/item/blue_fat_fish.png)

## 功能

| 特性 | 说明 |
|---|---|
| 回满饥饿 | 饥饿值 +20，饱和度 +20 |
| 生命恢复 I | 食用蓝色大肥鱼获得 2 分钟（2400 tick）生命恢复 I |
| 随时可食 | 饥饿值满时仍可食用 |
| 堆叠 | 上限 64 |
| 合成 | 任意生鱼（鳕鱼 / 鲑鱼 / 热带鱼 / 河豚）+ 蓝色染料，无序合成 |
| 钓鱼 | 钓鱼战利品表 40% 概率产出 |
| 成就 | 首次食用解锁「蓝色大肥鱼的眷顾」 |
| 钢盔 | 三块铁锭扣成倒 V 形合成，料理钢盔大肥鱼的材料 |
| 钢盔大肥鱼 | 钢盔摆在蓝色大肥鱼正上方合成，食用得力量 I + 抗性提升 I |
| 磐石·钢盔 | 铁块/钻石/铁块 · 黑曜石/钻石块/黑曜石 · 金块/钢盔/金块 |
| 磐石·钢盔大肥鱼 | 蓝色大肥鱼在上、磐石·钢盔在下合成；等同原版重锤，自带击退 I |
| 蓝色小肥鱼 | 1 个蓝色大肥鱼无序合成得到 4 个 |
| 一亿token | 把蓝色小肥鱼丢在地上，铁砧落下砸中即获得，1:1 |
| 大白饭 | 8 个一亿token + 1 个碗（3×3），回满饥饿与饱和，另附饱和效果 2 分钟 |

物品提示语：`呜，布要吃我啊`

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

需要 JDK 25 与 Gradle 9.8.0。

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
  DeepSeekFishMod.java   模组入口
  ModItems.java          物品注册、食物属性、创造模式物品栏
  BlueFatFishItem.java   物品提示语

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
