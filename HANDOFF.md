# 交接文档：蓝色大肥鱼 Minecraft 模组

> 交接时间：2026-12-17　当前版本：**v1.4.0**
> 这份文档给人看：「这个项目是什么、现在到哪了、怎么跑、怎么发版、权限怎么收」。
> 给 AI 的操作规范在 [`AGENTS.md`](AGENTS.md)；老的 2026-12-02 交接文档是历史记录（第 7 节坑位仍有效），已经过时的地方以本文件为准。

---

## 0. 一句话

一个 Minecraft 食物/武器模组「蓝色大肥鱼」，支持 **8 个平台**，源码与官网都在 GitHub 上，每次发版走 GitHub Release 分发 jar。

```
仓库   https://github.com/cpncre/blue-fat-fish
官网   https://bluefish.twtss.top        （/、/guide/、/stats/）
下载   https://github.com/cpncre/blue-fat-fish/releases
```

---

## 1. 现状（2026-12-17）

**版本 v1.4.0**，8 个工程全部同版本：

| 平台 | 工程目录 | 加载器 | Java |
|---|---|---|---|
| 26.4 | `deepseek-fish-fabric-26_4` | Fabric | 25 |
| 26.3 | `deepseek-fish-mod` | Fabric | 25 |
| 26.2 | `deepseek-fish-262-fabric` | Fabric | 25 |
| 26.1.2 | `deepseek-fish-fabric-26_1_2` | Fabric | 25 |
| 26.1.1 | `deepseek-fish-fabric-26_1_1` | Fabric | 25 |
| 26.1 | `deepseek-fish-fabric-26_1` | Fabric | 25 |
| 26.2 | `deepseek-fish-262-forge` | Forge | 25 |
| 1.20.1 | `deepseek-fish-forge` | Forge | 17 |

**8 种物品**（详见 `GUIDE.md` / 官网 `/guide/`）：

| id | 名称 | 获取 |
|---|---|---|
| `blue_fat_fish` | 蓝色大肥鱼 | 任意生鱼 + 蓝色染料（无序）；钓鱼 40%；生命恢复 I 2 分钟 |
| `steel_helmet` | 钢盔 | 3 铁锭倒 V 形；材料 |
| `steel_helmet_fish` | 钢盔大肥鱼 | 钢盔在上 + 蓝鱼在下；力量 I + 抗性 I |
| `bedrock_steel_helmet` | 磐石·钢盔 | 3×3 九宫格；材料 |
| `bedrock_steel_helmet_fish` | 磐石·钢盔大肥鱼 | 蓝鱼在上 + 磐石钢盔在下；**继承原版重锤 MaceItem**，自带击退 I |
| `blue_small_fish` | 蓝色小肥鱼 | 1 蓝鱼拆 4 个 |
| `token` | 一亿token | **铁砧砸地上的蓝色小肥鱼**，1:1（代码实现，不是配方） |
| `rice` | 大白饭 | 8 token + 1 碗；回满 + 饱和效果 2 分钟 |

**网站**（GitHub Pages，源 `main` / `docs`，自定义域 `bluefish.twtss.top`）：
- `/` 主页（深海暗色）
- `/guide/` 玩家指南
- `/stats/` 数据面板（下载量快照，实时由 `docs/stats/data.json` 提供）
- `docs/cute.html`~`cute3.html` 是未上线的视觉备选，没被引用，可忽略或删

**统计**：
- Cloudflare Web Analytics（token 在页面脚本里）
- 51.LA（`LA.init` 在页面脚本里）
- 二者都挂在 `/`、`/guide/`、`/stats/` 三个页面；页面正文不再提及

**下载量**：`tools/gen_stats.py` 生成 `docs/stats/data.json`，GitHub Actions 每天 10:00 + 发 Release 后自动刷新。当前累计 55 次（截至 12-13）。

**规则与约定**：`AGENTS.md`（硬规则）；历史坑位见 `HANDOFF-blue-fat-fish.md` 第 7 节。

---

## 2. 目录地图

```
工作区根目录/
├─ AGENTS.md                 给 AI 的操作规范（新）
├─ HANDOFF.md                本文件
├─ HANDOFF-blue-fat-fish.md  老交接（2026-12-02，第 7 节坑位仍参考）
├─ README.md / GUIDE.md      仓库首页说明 / 玩家指南（Markdown）
├─ docs/                     网站（GitHub Pages 源目录）
│  ├─ index.html             主页
│  ├─ guide/index.html       玩家指南页
│  ├─ stats/index.html       数据面板
│  ├─ stats/data.json        下载量快照（工具生成，勿手改）
│  ├─ tex/                   站点图片
│  ├─ CNAME                  bluefish.twtss.top
│  └─ cute*.html             未上线备选
├─ tools/gen_stats.py        生成 data.json
├─ .github/workflows/update-stats.yml  自动刷新快照
├─ deepseek-fish-*           8 个工程（每个都是一套独立 Gradle 项目）
└─ 本地非仓库产物（不在 git）：
   C:\Users\cpnink\Desktop\deepseek-fish\mod\    ← 给玩家下载的 jar 集合
   _backup/                                    ← 旧图标备份
   _buildlogs/                                 ← 构建日志/截图（可删）
```

> `mod` 里只保留**最新版本**的 jar，旧版本按 `<版本号>/` 子目录归档（这是用户明确要求）。仓库里只有源码，jar 全部走 Release 附件。

---

## 3. 新电脑环境准备

1. **JDK**：26.x 用 JDK 25，1.20.1 用 JDK 17。Windows 上装 Azul Zulu 对应版本；路径按自己机器来（旧机器是 `C:\Program Files\Zulu\zulu-25` / `zulu-17`）。
2. **Gradle**：用 wrapper 或装 9.8.0（26.x）/ 8.1.1（1.20.1）。工程里带 `gradlew`，但旧机器一直直接用 `gradle.bat -p <工程> build`。
3. **gh CLI**：装 GitHub CLI，用**受限凭据**登录（见第 6 节）。
4. **网络**：首次构建要下 Minecraft/Fabric/Forge 依赖；如果下载卡住，检查 `gradle.properties` 里有没有残留代理（见坑）。
5. 克隆仓库：`git clone https://github.com/cpncre/blue-fat-fish.git`

---

## 4. 日常操作

### 4.1 改模组内容并发版（完整顺序，不能反）

1. 改 Java / 资源（贴图、`items/*.json`、`models/item/*.json`、`recipe/*.json`、`lang/*.json`、成就等）。
2. **升版本号**：8 个工程各 2 处，共 **16 处**（`build.gradle` + `fabric.mod.json` 或 `mods.toml`），UTF-8 无 BOM。
3. 构建 8 个工程（26.x 用 JDK25+Gradle 9.8.0，1.20.1 用 JDK17+Gradle 8.1.1）。
4. 校验 jar（开包看 version、贴图尺寸/哈希、配方 JSON）。
5. 复制到 `mod` 根目录并命名 `blue-fat-fish-{fabric|forge}-{MC版本}-{x.y.z}.jar`；把上一版本移进 `mod\<旧版本>\`。
6. **先 `git commit && git push`**（非常重要）。
7. 再 `gh release create vX.Y.Z --title ... --notes-file ... <8 个 jar>`。
8. 如需同步网页：改 `docs/`，再 commit/push；若要让 Release 源码包包含新提交，可 `git tag -f vX.Y.Z HEAD && git push -f origin vX.Y.Z`。

> 顺序反了会怎样：先 release 再 commit，tag 会打在旧 commit 上，Release 的 Source code 源码包永远是上一版。这个坑已经踩过并修过（v1.2.4 / v1.3.0 / v1.4.0 tag 已重指）。

### 4.2 改网页

编辑 `docs/index.html` 等，本地预览用 `python -m http.server`（不要用 `file://` 直接开，`fetch` 本地 JSON 会被 CORS 拦），提交推送即可，GitHub Pages 几十秒后更新。

### 4.3 刷新下载量

- 自动：Actions 每天 UTC 02:00（北京 10:00）+ 每次 Release 发布后触发。
- 手动：`python tools/gen_stats.py` 然后提交 `docs/stats/data.json`。

---

## 5. 硬规则（用户明确要求，不要违反）

1. **版本内容变了必须升版本号**，不允许改内容沿用旧号；共 16 处。
2. **`mod` 根目录只留最新版本**；旧版**移动**到 `mod\<旧版本>\`，不要复制。
3. **只做 26.x**（另有 1.20.1 已纳入正式发布）。1.16.5–1.21.11 等其他版本停止，未授权前不要扩展；新增平台要先确认。
4. 配方**不能与原版完全相同**（钢盔不能用水桶的 V 形，否则与水桶抢配方）。
5. 1.20.1 **没有磐石系列与两个成就**（原版无重锤）；其余内容同步。
6. 发版前先提交再建 Release。
7. 用户指令很简；改动范围、版本号、命名等细节按上面规则自己拍板并说明理由。

---

## 6. 权限：让它只能改这一个仓库怎么配

GitHub 侧的核心原则：**别用你自己账号的 `gh auth login` 全量授权**（那样它能操作你名下所有仓库）。用下面任一种把权限锁到 blue-fat-fish：

### 方案 A（推荐）：Fine-grained Personal Access Token（细粒度 PAT）

1. GitHub 头像 → **Settings** → **Developer settings** → **Personal access tokens** → **Fine-grained tokens** → **Generate new token**
2. **Expiration**：30 或 90 天（到期轮换）
3. **Repository access**：选 **Only select repositories** → 只勾 `blue-fat-fish`
4. **Permissions**（按需要最小授权）：
   - `Contents`: **Read and write**（代码 push、tag、Release 资产都靠它）
   - `Workflows`: **Read and write**（只有需要改 `.github/workflows` 时才给；不给也能正常推业务代码）
   - `Actions`: **Read and write**（只有需要触发/取消工作流时才给）
   - `Metadata`: Read（自动包含，不用管）
   - 其余全部 `No access`；**不要**给 `Administration`（改了就能改仓库设置/删内容）、`Pages`
5. 生成后复制 token（只显示一次）。
6. 新电脑：
   ```bash
   gh auth login --with-token < token.txt
   # 或只设环境变量，避免写盘：
   # setx GH_TOKEN <token>（Windows）
   ```
   验证：`gh auth status` 应只显示这个 token 的权限；`git push` 正常、访问其他仓库应 404/403。

### 方案 B：Deploy key（SSH，只能 push 这一个仓库）

仓库 **Settings → Deploy keys → Add deploy key**，勾 **Allow write access**。只能做 git 读写，**调 API 发 Release 不行**（仍需 PAT 或网页操作）。

### 方案 C：专用小号当协作者

新建一个 GitHub 账号，仓库 Settings → Collaborators 邀请成 **Write** 权限。该账号只能看到被邀请的仓库。代价是要维护一个小号。

### 一点提醒

GitHub 侧的权限只管「它能动哪个仓库」，**管不到本机文件**。如果要连本地也限制，需要给 AI 单独的 Windows 账户/容器/只读挂载，并做好备份。`docs/`、`*.jar` 等都在仓库/另处，丢了可从 Release 找回。

---

## 7. 常见坑（接手前扫一眼）

- **版本号改 16 处**；UTF-8 无 BOM；jar 名由 `archivesName + version` 自动生成。
- **构建输出常“假失败”**：Gradle 写 problems-report 超时或 stderr 警告会让 PowerShell 误判，检查 `build/libs` 产物为准。
- **Loom 版本**：26.4 必须 Loom 1.19.7（1.19.3 解析不了 26.4 的版本标识，会报 `"3-mojang"`）。
- **Fabric API 改名**：26.x 的 `ServerTickEvents.END_WORLD_TICK` 不存在，用 `END_LEVEL_TICK`；击杀事件用 `ServerLivingEntityEvents.AFTER_DEATH`。
- **Forge 26.2 事件**：`MinecraftForge.EVENT_BUS` 没了，用 `TickEvent.LevelTickEvent.Post.BUS`、`LivingDeathEvent.BUS`、`BuildCreativeModeTabContentsEvent.BUS` 等各自 BUS。1.20.1 才用传统 `MinecraftForge.EVENT_BUS`。
- **构造创造栏**：用 `CreativeModeTab.builder(Row.BOTTOM, 5)`（Fabric）/ `builder()`（Forge），不要占 TOP 行 7 号（原版食物栏）。
- **forge 26.2 / 1.20.1 的 `gradle.properties` 不能有 `systemProp.*` 代理**（本机关代理时需清）。
- **`gh` 调用前清代理**：本机有 `HTTPS_PROXY=127.0.0.1:36617` 时 gh 会 502；`unset HTTP_PROXY HTTPS_PROXY` 并设 `NO_PROXY=github.com,api.github.com`。
- **Windows 上 git push 的 TLS**：本机曾遇 `CRYPT_E_NO_REVOCATION_CHECK`，通过导根证书+openssl 后端解决；新机器若遇到同类错误，可走 `--no-verify`？不要，按旧文档处理或换 SSH。
- **`gh release create` 前必须 commit+push**（见 4.1）。
- **数据面板曾报 Failed to fetch**：页面直连 api.github.com 在国内不稳，已改成本地快照 `data.json`；不要改回去。
- **`file://` 预览 fetch 惨案**：本地预览请起 `http.server`。

---

## 8. 还没做/可选项（供接手参考）

- 1.20.1 是否补磐石系列：缺重锤，官方一直没做，默认跳过。
- 网站上 `cute*.html` 三个备选页面未上线，可删可留。
- wiki 图标目前本地托管；wiki 访问在国内/本机不稳（IPv6 问题可用 `curl -4`）。
- 本机脚本 `tools/gen_stats.py` 若在 Actions 外手动跑，需要 gh 或 `GITHUB_TOKEN`。

---

## 9. 联系与账号

- GitHub 账号：`cpncre`（仓库公开）
- 提交邮箱用 `204418320+cpncre@users.noreply.github.com`（避免暴露真实邮箱）
- 站点域名：`bluefish.twtss.top`（CNAME 在 `docs/CNAME`）
- 官方联系邮箱：`cpncre@163.com`（公开在页脚）

有问题先看 `AGENTS.md` 与 `HANDOFF-blue-fat-fish.md` 第 7 节。
