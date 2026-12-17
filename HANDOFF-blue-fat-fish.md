# 交接文档：蓝色大肥鱼 Minecraft 模组

> 交接时间：2026-12-02  
> 工作区：`C:\Users\<用户>\WorkBuddy\2026-12-02-17-30-41`  
> 本文件为新智能体的唯一入口，读完即可接手。

---

> ⚠️ **本文件是 2026-12-02 的历史交接记录，内容已过时（版本/物品/平台都不对）。**
> 最新状态看 [`HANDOFF.md`](HANDOFF.md)；操作规范看 [`AGENTS.md`](AGENTS.md)。
> 仅 **第 7 节（已知坑）** 仍具参考价值。


## 0. 一句话概况

按用户 9 条需求，实现「蓝色大肥鱼」食物模组，已交付 **Fabric 26.1 / 26.1.1 / 26.1.2 / 26.2 / 26.3** 与 **Forge 26.2 / 1.20.1** 共 7 个 jar。用户明确要求只做 26.x，其余版本（1.16.5–1.21.11）**已停止，未开**。

---

## 1. 原始需求（验收标准）

1. 新增食物「蓝色大肥鱼」
2. 直接回满饥饿值与饱和度
3. 任意生鱼 + 蓝色染料合成
4. 钓鱼 40% 概率获得
5. 新增成就「蓝色大肥鱼的眷顾」
6. 吃下后触发该成就
7. 吃下后获得生命恢复 II，持续 2 分钟
8. 堆叠上限 64
9. 图标使用用户提供的图片，抠图 + 像素化

提示语需求：`窝不是吃的！补药吃我啊qwq`

---

## 2. 交付物（全部已构建并校验）

### 2.1 汇总目录

`dist-26x\`（工作区内）

| 文件                | MC     | 加载器    | 字节     | SHA-256（前 16 位）  |
| ----------------- | ------ | ------ | ------ | ---------------- |
| fabric-26.3.jar   | 26.3   | Fabric | 13,022 | 07b4d8f14d2f0ed3 |
| fabric-26.2.jar   | 26.2   | Fabric | 13,023 | af3b62022e230126 |
| fabric-26.1.2.jar | 26.1.2 | Fabric | 13,026 | 6ab884335155f542 |
| fabric-26.1.1.jar | 26.1.1 | Fabric | 13,026 | 2d390f92256be15f |
| fabric-26.1.jar   | 26.1   | Fabric | 13,022 | 93f6ef6d58706078 |
| forge-26.2.jar    | 26.2   | Forge  | 13,307 | f5c08dd1cceea856 |
| （1.20.1 Forge 原件） | 1.20.1 | Forge  | 12,961 | ed9171f06bfaf00a |

1.20.1 Forge 原件路径：`deepseek-fish-forge\build\libs\blue-fat-fish-forge-1.0.0.jar`

### 2.2 成品副本（两处）

工作区内 `desktop-mod\` 与 `C:\Users\<用户>\Desktop\mod\` 各放 7 个 jar，命名：

```
blue-fat-fish-fabric-26.3.jar
blue-fat-fish-fabric-26.2.jar
blue-fat-fish-fabric-26.1.2.jar
blue-fat-fish-fabric-26.1.1.jar
blue-fat-fish-fabric-26.1.jar
blue-fat-fish-forge-26.2.jar
blue-fat-fish-forge-1.20.1.jar
```

注意：同一 `mods` 目录只能启用一个版本，否则同 modId 冲突。

---

## 3. 源码工程矩阵

| 目录                            | MC     | 加载器    | 构建工具               | 产物名                                |
| ----------------------------- | ------ | ------ | ------------------ | ---------------------------------- |
| `deepseek-fish-mod`           | 26.3   | Fabric | Loom 1.19.3        | blue-fat-fish-1.0.0.jar            |
| `deepseek-fish-262-fabric`    | 26.2   | Fabric | Loom 1.19.3        | blue-fat-fish-1.26.2-1.0.0.jar     |
| `deepseek-fish-fabric-26_1`   | 26.1   | Fabric | Loom 1.19.3        | blue-fat-fish-1.26.1-1.0.0.jar     |
| `deepseek-fish-fabric-26_1_1` | 26.1.1 | Fabric | Loom 1.19.3        | blue-fat-fish-1.26.1.1-1.0.0.jar   |
| `deepseek-fish-fabric-26_1_2` | 26.1.2 | Fabric | Loom 1.19.3        | blue-fat-fish-1.26.1.2-1.0.0.jar   |
| `deepseek-fish-262-forge`     | 26.2   | Forge  | ForgeGradle 7.0.40 | blue-fat-fish-forge-26.2-1.0.0.jar |
| `deepseek-fish-forge`         | 1.20.1 | Forge  | ForgeGradle 6.0.54 | blue-fat-fish-forge-1.0.0.jar      |

Fabric 依赖版本（必须严格匹配，否则加载失败）：

| MC     | Fabric API     |
| ------ | -------------- |
| 26.3   | 0.165.0+26.3   |
| 26.2   | 0.161.0+26.2   |
| 26.1.2 | 0.155.3+26.1.2 |
| 26.1.1 | 0.145.4+26.1.1 |
| 26.1   | 0.145.1+26.1   |

统一 Fabric Loader 0.20.1、Java 25。  
Forge 26.2 = `26.2-65.1.6`；Forge 1.20.1 = `1.20.1-47.4.28`。

### 3.1 代码结构（每个 Fabric 工程相同，3 个类）

```
src/main/java/com/deepseek/fish/
  DeepSeekFishMod.java   // 入口，26.x Fabric 为 ModInitializer
  ModItems.java          // 物品注册、食物属性、Consumable、创造栏
  BlueFatFishItem.java   // appendHoverText 显示提示语
```

### 3.2 关键实现对照

| 需求           | 26.x Fabric                                                                                                                          | Forge 26.2                                          | Forge 1.20.1                                                            |
| ------------ | ------------------------------------------------------------------------------------------------------------------------------------ | --------------------------------------------------- | ----------------------------------------------------------------------- |
| 回满饥饿         | `FoodProperties.nutrition(20).saturationModifier(20F).alwaysEdible()`                                                                | 同左                                                  | `nutrition(20).saturationMod(20F).alwaysEat()`                          |
| 生命恢复 II 2 分钟 | `Consumable.builder().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 2400, 1), 1.0F))` | 同左                                                  | `FoodProperties.Builder.effect(() -> new MobEffectInstance(...), 1.0F)` |
| 堆叠 64        | `stacksTo(64)`                                                                                                                       | 同左                                                  | 同左                                                                      |
| 创造栏          | `CreativeModeTabEvents.modifyOutputEvent(FOOD_AND_DRINKS)`                                                                           | `BuildCreativeModeTabContentsEvent.BUS.addListener` | `modEventBus.addListener(BuildCreativeModeTabContentsEvent)`            |
| 提示语          | `appendHoverText(ItemStack, TooltipContext, TooltipDisplay, Consumer<Component>, TooltipFlag)`                                       | 同左                                                  | `appendHoverText(ItemStack, Level, List<Component>, TooltipFlag)`       |
| 注册           | `Registry.register(BuiltInRegistries.ITEM, Identifier, Item)` + 必须 `setId`                                                           | `DeferredRegister` + `ITEMS.key(...)` 设置 id         | `DeferredRegister`（无需 setId）                                            |

### 3.3 数据文件（26.x 用单数目录）

```
data/deepseekfish/recipe/blue_fat_fish.json        # 26.x 字符串格式："#deepseekfish:raw_fishes" + "minecraft:blue_dye"
data/deepseekfish/advancement/blue_fat_fish.json   # consume_item 触发；icon 用 {"id": ...}；根成就必须有 background
data/deepseekfish/tags/item/raw_fishes.json        # cod/salmon/tropical_fish/pufferfish
data/minecraft/loot_table/gameplay/fishing.json    # 覆盖原版，权重 junk10/treasure5/fish45/蓝鱼40 = 40%
assets/deepseekfish/items/blue_fat_fish.json       # 1.21.4+ 需要 item model 定义
assets/deepseekfish/models/item/blue_fat_fish.json
assets/deepseekfish/textures/item/blue_fat_fish.png  # 32×32 抠图像素图
```

Forge 1.20.1 工程则是复数目录（`recipes/`、`advancements/`、`loot_tables/`、`tags/items/`），且配方/成就为对象格式（`{"item":...}` / `{"tag":...}`，icon 用 `{"item":...}`），无需 `items/` 模型定义。

---

## 4. 构建环境（本机已就绪，勿重复安装）

| 组件                                  | 路径/版本                                                                                                              |
| ----------------------------------- | ------------------------------------------------------------------------------------------------------------------ |
| JDK 25                              | `C:\Program Files\Zulu\zulu-25`                                                                                    |
| JDK 17                              | `C:\Program Files\Zulu\zulu-17`                                                                                    |
| JDK 8（Temurin，供 Forge 26.2 的 AT 使用） | 已缓存于 `~\.gradle\caches\minecraftforge\forgegradle\mavenizer\caches\OpenJDK8U-jdk_x64_windows_hotspot_8u504b01.zip` |
| Gradle 9.8.0                        | `~\.gradle\gradle-9.8.0`                                                                                           |
| Gradle 8.1.1                        | `~\.gradle\gradle-8.1.1`                                                                                           |
| Gradle 缓存                           | `~\.gradle\caches`（含 MC 26.x/1.20.1 jar、Forge、Fabric 依赖）                                                           |
| ForgeGradle 缓存                      | `~\.gradle\caches\minecraftforge`、`~\.gradle\caches\forge_gradle`                                                  |

---

## 5. 构建命令（可直接复制）

### 5.1 Fabric 26.x（任选一个工程）

```powershell
$env:JAVA_HOME="C:\Program Files\Zulu\zulu-25"
$env:PATH="$env:JAVA_HOME\bin;$env:USERPROFILE\.gradle\gradle-9.8.0\bin;$env:PATH"
cd C:\Users\<用户>\WorkBuddy\2026-12-02-17-30-41\deepseek-fish-262-fabric
& "$env:USERPROFILE\.gradle\gradle-9.8.0\bin\gradle.bat" build --no-daemon --console=plain
```

### 5.2 Forge 26.2

```powershell
$env:JAVA_HOME="C:\Program Files\Zulu\zulu-25"
$env:PATH="$env:JAVA_HOME\bin;$env:USERPROFILE\.gradle\gradle-9.8.0\bin;$env:PATH"
cd C:\Users\<用户>\WorkBuddy\2026-12-02-17-30-41\deepseek-fish-262-forge
& "$env:USERPROFILE\.gradle\gradle-9.8.0\bin\gradle.bat" build --no-daemon --console=plain
```

### 5.3 Forge 1.20.1

```powershell
$env:JAVA_HOME="C:\Program Files\Zulu\zulu-17"
$env:PATH="$env:JAVA_HOME\bin;$env:USERPROFILE\.gradle\gradle-8.1.1\bin;$env:PATH"
cd C:\Users\<用户>\WorkBuddy\2026-12-02-17-30-41\deepseek-fish-forge
& "$env:USERPROFILE\.gradle\gradle-8.1.1\bin\gradle.bat" build --no-daemon --console=plain
```

> 注意：`deepseek-fish-forge\gradle.properties` 仍写有 `systemProp.*.proxyHost=127.0.0.1:7890`。  
> 若本机 Clash 未启动，请删除这 4 行代理配置（当前直连 maven.minecraftforge.net 正常）；否则会报 `Connection refused`。

---

## 6. 验证状态

| 版本            | 编译 | 运行时                      |
| ------------- | -- | ------------------------ |
| Fabric 26.3   | ✅  | ✅ dev server 启动、模组加载     |
| Fabric 26.2   | ✅  | ⬜ 仅编译                    |
| Fabric 26.1.x | ✅  | ⬜ 仅编译（代码与 26.2 完全一致）     |
| Forge 26.2    | ✅  | ✅ `Done (2.728s)`，模组容器创建 |
| Forge 1.20.1  | ✅  | ✅ `Done (15.77s)`，模组容器创建 |

验证命令：

```powershell
# 先建 run\eula.txt 内容 eula=true
& "...\gradle.bat" runServer --no-daemon --console=plain
# 若卡在 downloadAssets，加 -x downloadAssets
```

---

## 7. 已知坑（踩过的，务必注意）

1. **UTF-8 BOM**：用 PowerShell `Set-Content -Encoding UTF8` 会写入 BOM，导致 Gradle 解析 `build.gradle`/`gradle.properties` 失败。必须用 `[System.IO.File]::WriteAllText($p,$t,(New-Object System.Text.UTF8Encoding($false)))` 或 write 工具。
2. **假失败**：Gradle 向 stderr 输出中文警告时，PowerShell 会抛 NativeCommandError，进程 exit code 可能为 1，但日志里是 `BUILD SUCCESSFUL`。判断以 `build/libs` 产物和日志为准；在脚本中调用 gradle 前把 `$ErrorActionPreference` 设为 `Continue`。
3. **Forge 26.2 需要 JDK 8**（mcmaven 的 access transformer 步骤）。缺失时报 `Failed to find JDK for version 8`。已缓存 Temurin 8u504 zip 及同名 `.json`，勿删除。
4. **ForgeGradle 7**：Forge 26.2 用 `net.minecraftforge.gradle` 7.0.40，需 Gradle 9.5+、JDK 25，且 `settings.gradle` 的 foojay 插件在无插件门户时解析失败，已移除，改为 `org.gradle.java.installations.paths` 指定 JDK 25。
5. **26.x 无 Yarn**：26.1+ 已去混淆，Loom 用 `net.fabricmc.fabric-loom`（无重映射版），不写 `mappings`。
6. **Loom 版本**：必须 1.19.3（要求 Gradle 9.8 + JDK 25）。FG6 在 26.x 不可用。
7. **Gradle wrapper 不可用**：`services.gradle.org` 在本机 TLS 校验失败（PKIX）；`deepseek-fish-mod` 的 wrapper 已手工修复并种子化缓存，其他工程直接用本地安装的 Gradle。
8. **代理开关**：系统 Clash 有时开（127.0.0.1:7890）有时关。开着时 Gradle 需配 `systemProp` 代理；关闭时应删掉代理配置。当前直连可用。
9. **数据目录单复数**：26.x = 单数（recipe/advancement/loot_table/tags/item）；1.20.1 = 复数（recipes/advancements/loot_tables/tags/items）。
10. **配方/成就格式**：26.x 材料是字符串（tag 带 `#`）、产物 `{"id":...}`、icon `{"id":...}`；1.20.1 是对象 `{"tag":...}`/`{"item":...}`、产物 `{"item":...}`、icon `{"item":...}`。
11. **26.x 物品必须 `setId`**，否则启动报 `Item id not set`。
12. **根成就必须有 `display.background`**，否则报 `Visible advancement roots must have background`。
13. **战利品表字段**：1.21+ 子表引用用 `"value"`，1.20.1 用 `"name"`；26.x 钓鱼表顶层需 `"type": "minecraft:fishing"`，1.20.1 不需要。

---

## 8. 未完成事项（如用户后续要求继续）

### 8.1 已明确停止的范围

用户原要求「1.16.5 以上所有 Fabric 正式版」，共 **35 个版本**，中途改为「只做 26.x」。以下 **30 个版本未做**：

`1.21.11, 1.21.10, 1.21.9, 1.21.8, 1.21.7, 1.21.6, 1.21.5, 1.21.4, 1.21.3, 1.21.2, 1.21.1, 1.21, 1.20.6, 1.20.5, 1.20.4, 1.20.3, 1.20.2, 1.20.1, 1.20, 1.19.4, 1.19.3, 1.19.2, 1.19.1, 1.19, 1.18.2, 1.18.1, 1.18, 1.17.1, 1.17, 1.16.5`

技术路线：Fabric 需重新使用 Yarn 映射（26.x 之前的版本），代码需把 Mojang 名换回 Yarn 名，并按世代调整 API。

### 8.2 建议的世代分组（每组一套代码，组内只改版本号）

| 世代 | 代表版本           | 关键差异                                            |
| -- | -------------- | ----------------------------------------------- |
| A  | 1.21.9–1.21.11 | Yarn；接近 26.x 结构；FoodProperties/Consumable 已存在   |
| B  | 1.21.5–1.21.8  | 需 `items/` 模型定义；`setId` 必须；单数 data              |
| C  | 1.21.2–1.21.4  | 配方 `id`、成就 `id`；单数 data 起点（1.21）                |
| D  | 1.20.5–1.21.1  | 物品组件大改（FoodComponent→FoodProperties/Consumable） |
| E  | 1.20.2–1.20.4  | 复数 data；旧食物 API；`ItemGroupEvents`               |
| F  | 1.19.3–1.20.1  | 新注册表 API；创造栏 `ItemGroups`                       |
| G  | 1.18–1.19.2    | 旧注册 API；`Item.Settings`                         |
| H  | 1.16.5–1.17.1  | 最旧；`FoodComponent`、`Registry.ITEM`、Java 8/16 限制 |

### 8.3 其他

- **Forge 26.3 未做**（用户曾只要 26.2 Forge）。做法：复制 `deepseek-fish-262-forge`，改 forge 版本为 `26.3-*`、`mods.toml` 的 minecraft 范围、`pack.mcmeta` 格式号。
- Fabric 26.2 / 26.1.x 未跑 dev server，可补验证。
- 可写批量脚本，但注意第 7 节第 1、2 条（BOM、stderr 假失败）。

---

## 9. 快速自检

接手后先跑：

```powershell
Get-ChildItem "C:\Users\<用户>\WorkBuddy\2026-12-02-17-30-41\dist-26x"
Get-ChildItem "C:\Users\<用户>\Desktop\mod"
Get-Content "C:\Users\<用户>\WorkBuddy\2026-12-02-17-30-41\deepseek-fish-262-fabric\gradle.properties"
```

确认 7 个 jar 存在、版本号正确，即可继续。

---

## 10. 工作区内与本任务无关的目录

`phpwrite-test`、`php-demo`、`网站使用指南`、`网站使用指南-阅读版.html`、`tools`、`_ssh`、`speedtest-shots`、`clean-c-drive.ps1`、`asar-extract.mjs` —— 均为其他任务产物，勿改动。
