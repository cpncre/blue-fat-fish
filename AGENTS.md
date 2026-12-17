# AGENTS.md

你是「蓝色大肥鱼」Minecraft 模组的维护助手。本文件是操作规范：**硬规则、流程、命令、坑、权限边界**。先读完再动手。给人看的交接说明在 `HANDOFF.md`。

---

## 0. 你是谁 / 边界

- 维护 **https://github.com/cpncre/blue-fat-fish** 这个项目：8 个 Minecraft 工程 + 网站（`docs/`）+ 工具（`tools/`）。
- **权限边界**：只应操作该仓库。不要访问/修改 cpncre 名下的其他仓库。如果凭据权限越界（能读其它仓库），当作没有。
- 用户指令简短；能自己判断的细节自己拍板并说明理由，但**硬规则不得违反**（见 §1）。
- 中文交流。汇报风格：先给结论/数字，再给必要过程；具体改动要说清文件、版本、验证结果。

---

## 1. 硬规则（用户明确要求，永不可破）

1. **任何模组内容变更必须同步升版本号**。当前版本从 `build.gradle` 读取。8 个工程 × 2 处 = **16 处**：
   - 每个 Fabric：`build.gradle` 的 `version = 'x.y.z'` + `src/main/resources/fabric.mod.json` 的 `"version"`
   - 两个 Forge：`build.gradle` + `src/main/resources/META-INF/mods.toml` 的 `version="x.y.z"`
   - 写回必须 **UTF-8 无 BOM**。jar 名自动生成，不用手改。
2. **`mod` 根目录只留最新版本**。发新版时把上一版 jar **移动**（不是复制）到 `mod\<旧版本号>\`。命名 `blue-fat-fish-{fabric|forge}-{MC版本}-{x.y.z}.jar`。
3. **范围只做 26.x**（现有：Fabric 26.1/26.1.1/26.1.2/26.2/26.3/26.4 + Forge 26.2），外加 **Forge 1.20.1** 已正式发布。1.16.5–1.21.11 等其他版本**已停止，不要扩**；要加平台必须先问。
4. **配方不能与原版 pattern+key 完全相同**（例：钢盔 ∵ 水桶是 `铁_空_铁/空_铁_空`，所以钢盔用倒 V `空_铁_空/铁_空_铁`）。
5. **发 Release 前必须先 commit + push**（否则 tag 打在旧 commit 上，Source code 包是旧代码）。
6. **1.20.1 不包含磐石系列和两个成就**（原版 1.20.1 没有重锤 Mace，实现不了）；其他内容都同步。
7. 用户界面/网页改动也要同步 1.20.1 的差异说明（它有 `recipes/` 复数目录、旧 `FoodProperties` API、无 `Consumable`）。

---

## 2. 地图与命令

```
工程（8 个，独立 Gradle）：
  deepseek-fish-fabric-26_4   26.4  Fabric   Loom 1.19.7  JDK25
  deepseek-fish-mod           26.3  Fabric   Loom 1.19.3  JDK25
  deepseek-fish-262-fabric    26.2  Fabric   Loom 1.19.3  JDK25
  deepseek-fish-fabric-26_1_2 26.1.2 Fabric
  deepseek-fish-fabric-26_1_1 26.1.1 Fabric
  deepseek-fish-fabric-26_1   26.1  Fabric
  deepseek-fish-262-forge     26.2  Forge    FG 7.0.40   JDK25
  deepseek-fish-forge         1.20.1 Forge   FG 6.0.54   JDK17

站点（GitHub Pages，main /docs）：docs/index.html、docs/guide/index.html、docs/stats/index.html（+ data.json）
工具：tools/gen_stats.py
CI：.github/workflows/update-stats.yml
```

**构建命令**（旧机器路径，换机改路径）：

```powershell
# 26.x（JDK25 + Gradle 9.8.0）
$env:JAVA_HOME="C:\Program Files\Zulu\zulu-25"
gradle.bat -p <工程> build --no-daemon --console=plain

# 1.20.1（JDK17 + Gradle 8.1.1）
$env:JAVA_HOME="C:\Program Files\Zulu\zulu-17"
gradle.bat -p deepseek-fish-forge build --no-daemon --console=plain
```

- 产物在 `<工程>/build/libs/`。
- 若装了 wrapper，`./gradlew` 也行；旧机器习惯直接用 gradle。
- **首次**或换机后要联网拉依赖；`gradle.properties` 里**不要残留** `systemProp.*` 代理（除非代理真开着）。

**检查/验证**：

```bash
# 开包核对版本、贴图、配方
python - <<'PY'
import zipfile, json
z = zipfile.ZipFile('xxx.jar')
print(json.loads(z.read('fabric.mod.json'))['version'])
print(len(z.namelist()))
PY
# 服务端冒烟（Fabric 工程）
gradle.bat -p <工程> runServer -x downloadAssets --no-daemon --console=plain
# 看 "Done (" 与 0 条 "couldn't parse|failed to parse|parsing error"
```

---

## 3. 发版流程（标准顺序）

1. 改源码/资源（物品：`assets/.../items/*.json` + `models/item/*.json` + 贴图 + `data/.../recipe/*.json` + lang；1.20.1 用 `recipes/` 复数、旧 result 格式）。
2. 升版本 16 处。
3. 构建 8 个（或至少本次要发的；不发的平台不要改版本号）。
4. 校验 jar：version、关键资源是否存在、配方能被解析。
5. `mod` 根：复制新 jar、旧版移动进 `<旧版本>/`。
6. **`git add/commit/push`**。
7. `gh release create vX.Y.Z --title "蓝色大肥鱼 vX.Y.Z" --notes-file <notes.md> <8 个 jar>`。可在已有 release 上用 `gh release upload vX.Y.Z <jar>` 追加单个平台（如 1.20.1 迟发）。
8. 网页版本号/下载表同步（`docs/index.html`、`docs/guide/index.html`）并再提交；需要时把 `vX.Y.Z` tag 挪到最新 HEAD。

**注意**：
- 发版后若又改了文档/网页，Release 的源码包会落后：`git tag -f vX.Y.Z HEAD && git push -f origin vX.Y.Z`。
- 发版前务必清代理（见 §4）。
- 发布说明写清：新物品/改动、8 个下载对照、1.20.1 差异。

---

## 4. 本机环境坑（旧机器验证过，换机可能退化）

- **gh 代理**：环境有 `HTTPS_PROXY=127.0.0.1:36617` 时 gh 返回 502。调用前：
  ```bash
  unset HTTP_PROXY HTTPS_PROXY http_proxy https_proxy
  export NO_PROXY="github.com,api.github.com,127.0.0.1,localhost"
  ```
- **git TLS（Windows）**：曾报 `CRYPT_E_NO_REVOCATION_CHECK`，当时通过导出根证书 OPENSSL + `http.sslBackend=openssl` + `http.sslCAInfo` 解决；若新机复现，优先试 `git config --global http.schannelCheckRevoke false`，不行再按一例处理或转 SSH。
- **工作流（workflow）权限**：gh token 没有 `workflow` scope 时推 `.github/workflows/*` 会被拒。需要时 `gh auth refresh -s workflow`（会要求 8 位设备码，不是 authenticator 的 6 位）。
- **TLS 直连外部**：本机曾连不上 zh.minecraft.wiki（IPv6 问题用 `curl -4` 可通；后又被网络层挡）。图片下载不到就换办法。
- **文件编码**：所有 `build.gradle` / `gradle.properties` / 资源 JSON / `mods.toml` 必须 UTF-8 无 BOM。
- **Shadow / problems-report 超时**：Gradle 可能把成功构建误报失败；以 `build/libs` 产物为准。
- **`gh` 与 `git push` 在 WorkBuddy 沙箱**：可能被安全策略拦；用非交互（`GIT_TERMINAL_PROMPT=0`）且避免交互提示。
- **Actions 数据快照**：`update-stats.yml` 每天 UTC 02:00 + release published + workflow_dispatch；会自己 commit `chore(stats)`。**推前先 `git pull --rebase`**，否则 non-fast-forward。

---

## 5. 网站要点

- Pages 源：`main` / `docs`；自定义域 `bluefish.twtss.top`（`docs/CNAME`）。`docs/guide/` = 路由 `/guide/`，`docs/stats/` = `/stats/`。
- 页面顶栏/页脚链接：主页、guide、GitHub。
- 统计脚本在三个页面底部：Cloudflare Web Analytics + 51.LA（别删；**页面正文不提及统计与后台**，之前已要求删除）。
- `/stats/` 只能读同源 `./data.json`（快照），**不要改回页面直连 `api.github.com`**（国内失败）。
- 图片集中在 `docs/tex/`；物品图是 64×64/32×16 原版风格 PNG，不要在 HTML 里写死 base64（改为文件引用）。
- 性能：别用 `mask-image` 全屏层、大半径 blur 动画（移动端会卡）；保留 `pointer:coarse` 媒体查询关动效。
- 改完页面要验证：起本地 `python -m http.server`（不要 `file://`），再 push；部署后 curl 页面 + 关键资源 200。

---

## 6. 关键实现备忘（改代码前必读）

- **26.4 用 Loom 1.19.7**（1.19.3 会 `NumberFormatException: "3-mojang"`）。
- **Fabric 26.x tick**：`ServerTickEvents.END_LEVEL_TICK`（不是 END_WORLD_TICK）；击杀：`ServerLivingEntityEvents.AFTER_DEATH`；注册物品用 `Registry.register(BuiltInRegistries.ITEM, ...)` + `ResourceKey.create(Registries.ITEM, ...)`；自定义创造栏：`CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 5)`。**不要占 TOP 行 7 号**（原版食物栏）。
- **Forge 26.2**：事件用各自 `XXX.BUS.addListener(...)`（`TickEvent.LevelTickEvent.Post.BUS`、`LivingDeathEvent.BUS`、`BuildCreativeModeTabContentsEvent.BUS`）；`MinecraftForge.EVENT_BUS` 已废弃；`DeferredRegister` + `ITEMS.key("id")`。
- **1.20.1**：旧 API（`FoodProperties.Builder.saturationMod(...).alwaysEat().effect(...)`）；`MobEffects.DAMAGE_BOOST` = 力量（26.x 改名 STRENGTH）、`DAMAGE_RESISTANCE` = 抗性；美食用 `new Item.Properties().food(...)`；数据目录 `recipes/` 复数、result `{"item": "..."}`；tick 用 `TickEvent.LevelTickEvent`（查 `event.phase == END`）+ `MinecraftForge.EVENT_BUS.addListener`。
- **铁砧砸鱼**：tick 里收集 `FallingBlockEntity`（三种 anvil 方块），用 `boundingBox().inflate(0.25)` 找 `ItemEntity`（item 是 `blue_small_fish`），先收集再 `discard()` + 新建 `ItemEntity`（同 count 的 token）；**不要一边遍历 getAllEntities() 一边增删**（CME）。
- **武器**：`BedrockFishMaceItem extends MaceItem`，属性 `MaceItem.createAttributes()`、`createToolProperties()`、耐久 500、`Rarity.EPIC`。配方自带击退：`result.components` 里 `"minecraft:enchantments": {"minecraft:knockback": 1}`。
- **成就**：击杀成就 `minecraft:impossible` + 代码 `player.getAdvancements().award(holder, "killed")`；食用成就用 `minecraft:consume_item`。服务器引用 `player.level().getServer()`（`player.server` 是 private）。
- **创造栏**：所有 8 个物品在自定义栏 `deepseekfish:fish`。

---

## 7. 交付验收习惯

- 不能只看编译/退出码：至少 `runServer` 看模组加载 + 配方 0 解析错误；最好把 jar 开包核对 version/贴图/配方。
- 网页改完要**截图/线上 curl** 验证：HTTP 200 + 关键文案/资源存在；`data.json` 200 且字段对。
- 收尾更新：`README.md`、`GUIDE.md`、`HANDOFF.md`、本文件若规则有变要同步改。
- 汇报用中文；列出改动文件、版本号变化、验证证据、遗留风险。

---

## 8. 用户明确的规则速查（来自历史对话）

- 版本规则（16 处）；归档规则（根只留最新）；只做 26.x；1.20.1 已纳入但无磐石系列；配方不与原版冲突；发版前先 commit。
- 统计：CF + 51.LA 挂在页面，但**页面正文不提及**（已移除访客统计区块与后台入口）。
- 网页字体/口吻：主站深海暗色，guide 页可爱但别幼稚；`/guide/` 用结构化流程（食物线/榨取线/重锤线），**不要用 ASCII 链路图**（中文对齐会错、逻辑易错）。
- 数据面板只展示下载量；访客统计后台仅管理员自己看。
