# Home（RikkaHub 个人定制版）开发与验收日志

## 0. 项目基线与安全红线
- **仓库**：`whale-Liu24/rikkahub-keep`（Public，fork 自 `rikkahub/rikkahub`，默认分支 `master`）
- **不可违背红线**：
  1. **1.8 物理隔离**：绝不触碰手机原有官方 1.8 版（包名 `me.rerere.rikkahub`），定制版永久锁死独立包名 `me.rerere.rikkahub.keep`，禁止应用内触发官方更新。
  2. **公开仓库零敏感**：严禁在代码、日志、提交信息中写入任何签名密码、Keystore 文件、API Key 或个人隐私内容。
  3. **低侵入原则**：定制主题、Markdown 预处理等尽量独立成新文件，减少改动上游源码，方便未来 `Sync fork` 升级。
- **本地与云端资产现状**：
  - 专属 50 年期 PKCS12 正式签名密钥已完成本地离线备份（永不入库）。
  - 仓库 Actions Secrets 已配置齐全 4 项签名凭证：`KEEP_KEYSTORE_BASE64`、`KEEP_KEYSTORE_PASSWORD`、`KEEP_KEY_ALIAS`、`KEEP_KEY_PASSWORD`（明文永不记录）。

---

## 1. 阶段 0 & 阶段 1：体检、同步、隔离与正式签名 CI（✅ 已完成）

### 完成内容
- **版本同步**：对齐官方上游 **3.3.1** 基线。
- **双开隔离与去噪**（[`5d9ecee`](https://github.com/whale-Liu24/rikkahub-keep/commit/5d9ecee0a8a0aa33c8fe0a7feb27cb27288fb634)）：
  - 锁定全变体包名为 `me.rerere.rikkahub.keep`，移除 `.debug` 后缀；核查 15 个 Manifest，Provider authorities 均为 `${applicationId}` 动态隔离；自定义 scheme 改为 `rikkahub-keep`。
  - 应用名称改为 `Home`；移除官方更新检查（`UpdateCard` / `UpdateChecker`）、更新通知开关及 Firebase/Google Services 依赖。
- **正式版云端流水线**（[`90622ae`](https://github.com/whale-Liu24/rikkahub-keep/commit/90622aea19ca777e4a0283e098f1d75bcc047cec)、[`a69117b`](https://github.com/whale-Liu24/rikkahub-keep/commit/a69117b) 及签名预检加固提交）：
  - 新增仅手动触发的工作流 `.github/workflows/build-home-release.yml`，输出 Artifact `Home-release-apk`。
  - 内置编译前 20 秒 `keytool` 开锁预检 + 上传前包名/应用名/Provider/签名断言。
  - **里程碑**：Run `#5` 绿勾通过（耗时 9m 39s），真机安装成功，与 1.8 版双开共存。

### 踩坑与解决备忘
1. **CI 环境反复失败（#1 / #2）**：手写 `sdkmanager` 安装命令与 runner 环境不匹配（报错 `command not found` / `platforms;android-37` 未找到）→ 直接复用上游 `daily-build.yml` / `release.yml` 的 JDK 21 + runner 内置 Android SDK 配置后一次通关。
2. **签名开锁失败（#3 / #4）**：编译 12 分钟后在 `:app:packageGithubRelease` 报 `keystore password was incorrect` → 重新核对覆写 Secrets 去除多余空白/前缀，并在工作流最前面增加 20 秒 `keytool` 预检，避免无效等待。
3. **前端长推理断流**：高推理强度偶发断流导致误停 → 改用中度推理并在异常时先只读查 `commits/master` 现场再续传。

---

## 2. 源码关键位置地图（阶段 0 核查沉淀）
（路径前缀：`app/src/main/java/me/rerere/rikkahub/`）
- **聊天页顶栏**：`ui/pages/chat/ChatPage.kt`（阶段 0 核查时 `TopAppBar` 容器色为 `Color.Transparent`，后续调整见阶段 2 和 2.5）
- **输入栏模糊**：`ui/components/ai/ChatInputHaze.kt`
- **主题色板**：`ui/theme/Color.kt`、`ui/theme/presets/`、`ui/theme/Theme.kt`
- **字号与行高**：`ui/pages/setting/SettingPreferencesUIPage.kt`、`data/datastore/Settings.kt`、`ui/components/message/ChatMessage.kt`
- **Markdown 渲染链**：外部依赖 BetterText（`com.github.re-ovo.bettertext:markdown`）；调用链 `ChatMessage.kt` → `ui/components/richtext/Markdown.kt` → `MaterialMarkdown.kt`

---

## 3. 阶段 2：Grok 质感界面重装 + 应用名单点配置（✅ 已完成）

### 完成记录

- 提交 [`918adbe`](https://github.com/whale-Liu24/rikkahub-keep/commit/918adbecbe8c99aa0485c90f81141c7bae316180)。[Run #6](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/45463934587) 通过签名构建、APK 校验和产物上传，耗时 9m 27s。
- BetterText `v0.1.6` 排版结论。正文行高为实际字号 × 1.6，段落间距为实际字号换算成 dp 后 × 1.25。默认字号 16 sp、系统字体缩放 100% 时，正文行高为 25.6 sp，段落和普通列表项间距约 20 dp，紧凑列表项约 6.7 dp。

### 验收清单

- [x] 阶段 1 装机前置确认。#5 的 Home APK 与官方 1.8 版共存。
- [x] 顶栏与状态栏实底遮挡，滚动时无透字重影。
- [x] 独立深炭灰主题可选，包含深浅两套色板。
- [x] 中英文正文行高、段落间距与列表间距已调优。
- [x] 字号范围 50%–200%，每档 2 个百分点。
- [x] 悬浮消息跳转按钮默认隐藏，可在设置中开启。
- [x] 应用名由 Gradle 的 `home_app_name` 单点定义，8 个多语言 `strings.xml` 恢复上游的 `app_name`。
- [x] 真机覆盖更新与数据保留已验收，官方 1.8 版保持独立。

---

## 4. 阶段 2.5（Grok 质感细节精修）（✅ 已完成）

- 提交 [`6c5d16b`](https://github.com/whale-Liu24/rikkahub-keep/commit/6c5d16b152ac12c5be004dc68a35402588932250)。[Run #7](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/45532065138) 通过签名构建、APK 校验和产物上传，耗时 9m 55s。

| 项目 | 改动前 | 改动后 |
|---|---|---|
| 普通助手正文，每侧 | 16 + 4 = 20 dp | 10 + 4 = 14 dp |
| 助手气泡正文，每侧 | 16 + 10 + 4 = 30 dp | 10 + 0 + 4 = 14 dp |
| 深炭灰 `background` / `surface` | `#141416` / `#1C1C1F` | 均为 `#0E0E10` |
| 输入栏 / 卡片 / 助手气泡 | `#1E1E21` / `#222226` / `#29292D` | `#18181B` / `#1B1B1E` / `#202024` |
| 正文 `onBackground` / `onSurface` | `#EAEAEF` | `#F0F0F4` |
| 列表圆点 `colorScheme.primary` | `#D7D2CB` | `#C5BFB7` |
| `TopAppBar` 静止及滚动底色 | 100% 不透明 `surface` | 100% 不透明 `background` |
| 正文 `letterSpacing` | 继承 Material 3 的 0.5 sp | 保留 0.5 sp，默认字号 16 sp、行高 25.6 sp |

边距按手机普通聊天布局计算，不含系统侧边栏、选择模式或宽屏抽屉。

### 验收清单

- [x] Run #7 的签名构建、包名与产物检查通过。
- [x] 真机核对普通及气泡模式的助手正文、用户气泡、引用与思考块、长代码块和消息操作图标，边距自然且无裁切。
- [x] 深炭灰暗色下滚动核对顶栏与状态栏，底色一致、无横带或透字，输入栏和气泡层次清晰。
- [x] 正式签名 APK 原地覆盖安装 Home 后保留对话记录，官方 1.8 版仍可独立使用。

### 阶段 2 & 2.5 踩坑与解决备忘

1. BetterText `v0.1.6` 没有独立的列表项间距参数。普通有序和无序列表沿用 `blockSpacing`，紧凑列表取其三分之一。
2. 缩略图并排对比发现，左右留白过宽会迫使字号调小，顶栏浅灰带也会割裂阅读区。缩小左右留白、压深炭灰底色并让顶栏与背景同色后，阅读观感显著改善。
3. 正式签名已通过覆盖更新验证，原有对话记录得以保留。后续使用同一正式签名升级 Home 可原地安装。

---

## 5. 阶段 3：Markdown 露星根治与纯净重导（✅ 已完成）

### 完成记录

- App 侧提交 [`c85b22a`](https://github.com/whale-Liu24/rikkahub-keep/commit/c85b22a6530a6c2631e71f9edb1ddbbe45b87532) 新增 `HomeMarkdownNormalizer.kt` 和 `HomeMarkdownNormalizerTest.kt`，在 `MaterialMarkdown.kt` 接入规范化，并在 `build-home-release.yml` 的签名预检后增加 JVM 单测闸门。
- [Run #8](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/45538403185) 通过 BetterText JVM 单测、签名构建、APK 校验和产物上传，耗时 9m 40s。
- 本地侧验收记录。使用移除旧人工垫空格补丁、保留思考计时修复（`startTime` / `duration`）的纯净脚本重导原始历史记录。真机正文和流式输出验收通过。

### 验收清单

- [x] 脱敏结构单测绿灯：针对「全角标点/Emoji 紧贴 `**`」「加粗嵌套加粗」两类脱敏用例，通过 BetterText 真实解析验证无露星。
- [x] 零误伤保护：代码块、行内代码、数学公式（`$` / `$$`）以及普通星号不被误改。
- [x] 流式吐字稳定：新发带加粗与 Emoji 的对话时，流式输出不闪烁、不崩溃。
- [x] 历史记录纯净重导：用纯净脚本重导原始记录后，原露星段落全部正常渲染。
- [x] 仓库零隐私泄漏：测试代码与日志中不含任何个人对话原文。

### 阶段 3 踩坑与解决备忘

1. JVM 下 `U+200B` 无法通过 `CommonDefsImplJvm.kt` 的空白判定。`U+200A`（Hair Space）通过 `Character.isSpaceChar`，用来在开闭失败的 `**` 外侧精确补边界。
2. 嵌套加粗修复收紧为括号包裹的同行结构，保留普通并列加粗。CI 用 BetterText 的真实静态及流式解析器做回归测试。
3. 导入脚本移除旧的人工垫空格补丁后，原始文本交给 App 渲染层统一处理。此次重导验收覆盖了旧补丁拆裂嵌套星号的问题。

---

## 6. 阶段 4（方案 B）：护眼细节打磨 + 历史预览页改回左右气泡与时间戳（✅ 已完成）

- 提交 [`46dc376`](https://github.com/whale-Liu24/rikkahub-keep/commit/46dc376198e8ac0af4db5cbd1bd3377674a3af53)。[Run #9](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/45623496664) 通过 JVM 单测、签名构建、APK 校验与产物上传，耗时 10m 26s。
- 真机验收按项目验收记录归档。

### 方案 B 实现摘要

- 深炭灰暗色用户气泡使用 `#242428` 底色和 `#F0F0F4` 文字。用户气泡单击不再进入编辑，三点菜单仍可编辑。
- 思考正文去除 32 dp 的额外起始缩进。字号按正文基准的 90% 乘聊天字号比例计算，最低 12 sp，行高为字号的 1.55 倍。
- 历史预览按原始消息节点逐条展示，用户靠右、助手靠左。有效时间戳显示在气泡下方，搜索按条计数，点击按消息 ID 找到当前索引。压缩检查点继续使用独立卡片。

### 改动文件

- `ui/theme/presets/GrokCharcoalTheme.kt`
- `ui/components/message/ChatMessage.kt`
- `ui/components/ui/ChainOfThought.kt`
- `ui/components/message/ChatMessageReasoning.kt`
- `ui/pages/chat/ChatListPreview.kt`
- `docs/HOME_LOG.md`

以上 Kotlin 路径以 `app/src/main/java/me/rerere/rikkahub/` 为前缀。

### 验收清单

- [x] #9 通过现有 Markdown 单测闸门、正式签名和 APK 校验，覆盖安装后 Home 数据与官方 1.8 隔离正常。
- [x] 深炭灰用户气泡、选中态控件与正文可清晰区分。
- [x] 滑动对话时单击气泡不触发编辑，三点菜单编辑、长按选字复制及附件交互正常。
- [x] 思考正文对齐卡片内缘，在多个字号档位下可舒适阅读。
- [x] 预览页左右气泡、逐条时间戳、搜索计数和点击定位准确，压缩检查点正常显示。

### 改动备忘

1. 用户气泡采用深炭灰暗色预设中的中性容器色。编辑入口保留在三点菜单，减少滚动误触。
2. 思考正文取消额外缩进，字号提高并设 12 sp 下限。工具步骤沿用原缩进。
3. 预览按单条消息筛选和计数。点击时通过消息 ID 重新查找原列表索引，避免将筛选后的序号用作跳转目标。

---

## 7. 阶段 4.5：收尾精修（24 小时制 & 可选自定义图标）（✅ 已完成）

- 主聊天与历史预览的当天时间统一为 `HH:mm`。历史预览的非当天时间保留短日期和时分。主聊天的非当天时间、消息详情及共用完整格式的聊天导出保留日期和 `HH:mm:ss`。
- 内置网页版聊天消息时间也改为 24 小时制，保留原有日期和秒数精度。

- 24 小时制提交 [`5290085`](https://github.com/whale-Liu24/rikkahub-keep/commit/5290085b7f1259b7dac41689530ceb50e24dbbea)。[Run #10](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/45645013858) 通过单测、签名构建、APK 校验和产物上传，耗时 12m 01s。
- 雪屋图标接入提交 [`8377bc4`](https://github.com/whale-Liu24/rikkahub-keep/commit/8377bc4d33a59ecd4ff0aa15c926b5c19df55fa7)。雪屋自适应桌面图标使用独立的 `home_ic_launcher`，前景引用已上传的雪屋 PNG，背景使用 `#4A9FF5`。图标未定义单色层，官方 20 个 PNG 资源保留。应用最低支持 API 26，无需旧版图标兜底。
- 聊天图片导出的顶部角标同步使用雪屋 PNG，保留原有 60 dp 尺寸。

### 验收清单

- [x] Run #10 通过现有单测闸门、签名构建和 APK 校验。
- [x] 按真机验收记录，简体中文和繁体中文下的主聊天、历史预览和消息详情均使用 24 小时制，日期精度保持原样。
- [x] [Run #11](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/45659428221) 通过单测闸门、签名构建、APK 校验和产物上传，工作流耗时 8m 43s。真机验收确认雪屋图标与导出角标生效。因自适应裁切偏紧，转入阶段 5 验收新版弯月构图。

---

## 8. 阶段 5（番外精修：顶栏 1.8 布局、整词搜索与弯月雪屋定稿）（✅ 已完成）

- 本节随 [`24ca857`](https://github.com/whale-Liu24/rikkahub-keep/commit/24ca857e6ed00119fae1dc6ba3c137c193e10d44) 提交。聊天顶栏从左到右为新建对话、对话地图、更多。新建用圆形加号气泡，对话地图可原位打开或关闭，更多保留导出和删除。
- 历史预览搜索在输入框与命中计数之间新增默认关闭的「整词」开关。筛选、计数和摘要高亮共用 ASCII 词边界匹配逻辑，中文仍可按子串搜索。新增纯 JVM 测试覆盖两种模式、摘要裁切和高亮区间。
- 弯月雪屋图标已随上传提交 [`67bf428`](https://github.com/whale-Liu24/rikkahub-keep/commit/67bf428a6d529bb19bbc0d2e136883dd59af485b) 到达 `master`，核对为 432×432 PNG。沿用桌面自适应图标和导出角标对该资源的引用。

### 验收清单

- [x] [Run #12](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/45877112541) 通过 Markdown 单测闸门、正式签名、APK 校验和产物上传，工作流耗时 8m 26s。
- [x] 按真机验收记录，弯月雪屋桌面图标和导出角标显示正常。
- [x] 真机核对顶栏顺序、新建对话图标与对话地图原位开关，更多菜单只显示导出和删除。
- [x] 真机核对整词开关默认关闭，开启后英文整词和中文搜索的计数、摘要高亮与点击跳转准确。

---

## 9. 阶段 5.1（#13）：对话地图切换动画改为 1.8 原地淡入淡出（✅ 已完成）

- 提交 [`9a27494`](https://github.com/whale-Liu24/rikkahub-keep/commit/9a27494d0b3ab393fc0ea4b851328a75d5d2f114)。[Run #13](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/45882778303) 成功，工作流耗时 13m 19s。
- [x] 原地淡入淡出已生效。长对话首次进入地图仍会因预览摘要冷算短暂闪空，转入阶段 5.2 优化。

---

## 10. 阶段 5.2（#14）：地图丝滑缓存、1.8 侧边栏图标与导出全链路升级（✅ 已完成）

- 实现提交 [`1a9c7e7`](https://github.com/whale-Liu24/rikkahub-keep/commit/1a9c7e7aa5e860d172eae123859d7f35fdf48d84)。[Run #14](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/45935753710) 成功，工作流耗时 8m 40s。

### 验收清单

- [x] Actions 通过 Markdown 单测闸门、签名预检、正式签名构建、APK 校验和产物上传。
- [x] 源码核对：地图摘要在聊天页后台预备，按消息复用未变化的摘要。数据就绪后开始 200 ms 淡变，搜索词和整词开关可恢复。
- [x] 源码核对：左上角使用 `HugeIcons.ListTree` 并沿用侧边栏打开逻辑。
- [x] 源码核对：顶栏导出初始选中 0 条。全选与取消全选可切换，未选有效消息时确认禁用。
- [x] 源码核对：长图移除域名与底部免责声明，保留标题、24 小时制时间和雪屋角标。截图前解码头像，保留彩色标志原色。
- [x] 源码核对：API 29+ 的 PNG 保存通过 MediaStore 写入 `Pictures/Home`，写入完成后发布到图库。
- [ ] API 26–28 回退到系统文件选择器，仅源码/分支逻辑核对，尚无实机验收记录。

真机反馈：保留左滑手势后，拖动叠加原地透明度淡变，手指移动与画面变化错位，切换发僵。继续评估 1.8 经典图标、消息头尾排布与输入栏样式。

---

## 11. 阶段 6.1（#15）：1.8 手感三件套（弹性缩放地图、Lucide 经典图标、消息头尾排布）（✅ 已完成）

- 提交 [`4364976`](https://github.com/whale-Liu24/rikkahub-keep/commit/43649767bc8b50bdc64f9a123ec7c3879d08446b)。[Run #15](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/45993848608) 成功，工作流从启动到完成耗时 10m 33s，`build` 作业耗时 10m 29s。
- 地图切换恢复 0.8 倍中心缩放和弹簧淡变。聊天列表保持挂载，沿用后台摘要缓存。横滑在松手达到距离或速度阈值后才切换，拖动期间画面保持稳定。
- 侧边栏与五个消息操作入口使用 Lucide 1.1.0 矢量，共七个图标，包含朗读停止态。独立文件保留 Lucide ISC 与 Compose 移植版 MIT 归属，无新增依赖。
- 助手与用户头像恢复 36 dp，头部上下各留 8 dp。助手时间位于名称下方，隐去头像或名称时仍可单独显示。用户启用头像时在昵称下显示时间，关闭头像时仍在底部显示。沿用独立时间开关和 24 小时制。
- 操作按钮为 32 dp、图标为 16 dp、横向间隔为 8 dp；常态图标用 88% 的正文色，保留原有较轻的统计行。

### 改动文件

- `ui/pages/chat/ChatList.kt`、`ui/pages/chat/ChatListSwipe.kt`、`ui/pages/chat/ChatPage.kt`
- `ui/components/ui/HomeIcons.kt`
- `ui/components/message/ChatMessage.kt`、`ui/components/message/ChatMessageAvatar.kt`、`ui/components/message/ChatMessageActions.kt`
- `docs/HOME_LOG.md`

以上 Kotlin 路径以 `app/src/main/java/me/rerere/rikkahub/` 为前缀。

### 验收清单

- [x] Run #15 通过 Markdown 单测闸门、签名预检、正式签名构建、APK 校验和产物上传。
- [x] 按真机验收反馈，对话地图的弹性缩放正常，左滑拖动无重影。
- [x] 按真机验收反馈，侧栏、复制、重试、朗读、翻译和横向更多 6 个入口显示 Lucide 原版图标。
- [x] 按真机验收反馈，36 dp 头像与消息头尾排布正常。

---

## 12. 阶段 6.2（#16）：左右边距回归 20 dp、消除侧边栏果冻回弹与统计行 1.8 平铺（✅ 已完成）

- 提交 [`d32b535`](https://github.com/whale-Liu24/rikkahub-keep/commit/d32b5352feda8d07a77fb1162f5590e5f85a28a8)。[Run #16](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/46016802160) 成功，工作流从启动到完成耗时 13m 09s，`build` 作业耗时 13m 03s。

### 改动摘要

- 聊天列表水平外距从 10 dp 恢复为 16 dp，叠加 Markdown 每侧 4 dp 后，普通助手正文和助手气泡正文均为每侧 20 dp。
- 手机端抽屉局部将默认空间动效改为 280 ms 的 `FastOutSlowInEasing` 单调缓动。其他规格委托给原动效方案，主聊天内容与抽屉内容各自恢复原方案。
- 消息统计恢复两行平铺。第一行使用累计输入、缓存命中与输出 token，零缓存时省略缓存项。第二行在有有效耗时时显示生成速度和秒数。两行使用 12 dp 图标，可自然折行，沿用统计显示开关和点击详情弹窗。文字与图标采用 `onSurfaceVariant` 的 82% 不透明度。

### 改动文件

- `ui/pages/chat/ChatList.kt`
- `ui/pages/chat/ChatPage.kt`
- `ui/components/message/ChatMessageNerdLine.kt`
- `docs/HOME_LOG.md`

以上 Kotlin 路径以 `app/src/main/java/me/rerere/rikkahub/` 为前缀。

### 验收清单

- [x] Run #16 通过 Markdown 单测闸门、签名预检、正式签名构建、APK 校验和产物上传。
- [x] 按真机验收反馈，普通助手正文与助手气泡正文的左右留白均为每侧 20 dp。
- [x] 按真机验收反馈，点击树形图标打开侧边栏时到位即停。
- 统计行已恢复两行平铺。点击展开和本地化缓存文案转入阶段 6.3 精简。

---

## 13. 阶段 6.3（#17）：统计行去展开纯英文复刻与用户底部去时间（✅ 已完成）

- 提交 [`1f0b812`](https://github.com/whale-Liu24/rikkahub-keep/commit/1f0b812a570800cf57b246759d919eaebc1da3a9)。[Run #17](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/46027972808) 成功，工作流从启动到完成耗时 13m 33s，`build` 作业耗时 13m 25s。

### 改动摘要

- 统计行改为静态两行，移除点击详情弹窗。第一行用带竖杆的上下箭头标记输入与输出 token，缓存命中大于 0 时在输入后显示英文 `(<cached> cached)`。有效耗时下，第二行用闪电和时钟图标标记 `tok/s` 与秒数。沿用数字缩写、自然折行和 82% 不透明度的 `onSurfaceVariant`。
- 移除主聊天用户消息操作行的底部时间。复制、重试和更多入口照常显示。用户头像开启时的昵称下时间、助手抬头时间及其兜底逻辑沿用原实现。

### 改动文件

- `ui/components/message/ChatMessageNerdLine.kt`
- `ui/components/message/ChatMessageActions.kt`
- `docs/HOME_LOG.md`

以上 Kotlin 路径以 `app/src/main/java/me/rerere/rikkahub/` 为前缀。

### 验收清单

- [x] Run #17 通过 Markdown 单测闸门、签名预检、正式签名构建、APK 校验和产物上传。
- [x] 按真机验收反馈，统计行以纯英文静态两行显示，点击无弹窗。
- [x] 按真机验收反馈，关闭用户头像时，用户气泡下方已无重复时间。
- 真机反馈统计行色值偏深，转入阶段 6.4 回调为 1.8 浅灰。

---

## 14. 阶段 6.4（#18）：统计行恢复 1.8 浅灰与输入栏纯视觉分体胶囊（✅ 已完成）

- 提交 [`884e8c4`](https://github.com/whale-Liu24/rikkahub-keep/commit/884e8c44a80bd1462858081451a021ec7afec7fe)。[Run #18](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/46036511575) 成功，工作流记录耗时 10m 40s，`build` 作业耗时 10m 35s。

### 改动摘要

- 统计行文字和 12 dp 图标恢复官方 1.8 的 `secondary` 50% 不透明度，沿用静态英文两行、自然折行与直箭头。
- 输入栏拆为 32 dp 圆角的文本胶囊和间隔 4 dp 的独立操作行。底色、1 dp 细边框及可选 Haze 效果仅应用于文本胶囊。深炭灰暗色胶囊取现有 `surfaceContainerLow`（`#18181B`）。附件预览与语音会话状态留在胶囊上方。
- 操作行左右各留 12 dp，按钮间隔 8 dp。模型与思考按钮可横向滚动，右侧保留附件与 ASR 入口，发送及停止按钮为 40 dp。沿用外层键盘与导航栏内边距、渐变遮罩，以及队列、补全、后台任务和录音时隐藏发送按钮的原有逻辑。

### 改动文件

- `ui/components/message/ChatMessageNerdLine.kt`
- `ui/components/ai/ChatInput.kt`
- `docs/HOME_LOG.md`

以上 Kotlin 路径以 `app/src/main/java/me/rerere/rikkahub/` 为前缀。

### 验收清单

- [x] Run #18 通过 Markdown 单测闸门、签名预检、正式签名构建、APK 校验和产物上传。
- [x] 按真机验收反馈，1.8 浅灰静态统计行通过。两行英文显示，点击无弹窗。
- [x] 按真机验收反馈，分体胶囊输入栏的现状可接受，外观定型。
- [ ] 键盘与列表留白、多行及全屏编辑、窄屏操作、队列、补全、附件、后台任务、语音会话、ASR、模糊及玻璃等分支仅作源码/编译核对，待按需实机覆盖。

---

## 15. 阶段 7（#19）：HTTP 请求日志默认常开、全链路脱敏与 50 条滚动持久化（✅ 已完成）

- 提交 [`09f2c12`](https://github.com/whale-Liu24/rikkahub-keep/commit/09f2c12b48743cce461cfe11e9d65dea7758ed2f)。[Run #19](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/46142411232) 成功，工作流耗时 13m 28s，`build` 作业耗时 13m 24s。

### 改动摘要

- 「记录请求」写入现有 `display_setting`。覆盖升级时缺失字段默认开启，手动关闭后跨进程保留；启动等真实设置加载后才开始采集。
- 请求及响应头、URL 和异常在进入日志前脱敏。Logcat 的 HEADERS 拦截器使用同一脱敏规则并限制输出字段。保留本机排查用的脱敏 JSON，超长 Base64 替换为占位字符串。
- 请求体跳过一次性、双工、非文本、未知长度及超过 4 MiB 的内容。实际读取受同一上限约束，瘦身后正文最多 512 KiB。响应体不读取。详情页在后台解析 JSON，纯文本回退限制预览长度。
- HTTP 日志在 `noBackupFilesDir/home-http-logs.jsonl` 中保留最近 50 条、最多 8 MiB。单写者异步原子写入，启动按 ID 合并，清空代次淘汰旧请求和迟到的恢复。Logs 页面订阅实时列表，普通文本日志仍只留内存。

### 新增文件

- `app/src/main/java/me/rerere/rikkahub/data/ai/HomeHttpLogSanitizer.kt`
- `app/src/main/java/me/rerere/rikkahub/data/ai/HomeHttpLogStore.kt`
- `app/src/test/java/me/rerere/rikkahub/data/ai/HomeHttpLogStoreTest.kt`

### 修改文件

- `app/src/main/java/me/rerere/rikkahub/RikkaHubApp.kt`
- `app/src/main/java/me/rerere/rikkahub/data/ai/RequestLoggingInterceptor.kt`
- `app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt`
- `app/src/main/java/me/rerere/rikkahub/di/DataSourceModule.kt`
- `app/src/main/java/me/rerere/rikkahub/ui/pages/log/LogPage.kt`
- `app/src/test/java/me/rerere/rikkahub/ui/components/richtext/HomeMarkdownNormalizerTest.kt`（增加日志测试入口，沿用现有 CI 筛选）
- `common/src/main/java/me/rerere/common/android/Logging.kt`
- `docs/HOME_LOG.md`

### 验收清单

- [x] Run #19 通过现有 JVM 单测闸门、签名预检、正式签名构建、APK 校验和产物上传。
- [x] 「记录请求」默认开启，手动关闭的设置可持久保存。
- [x] 按真机验收反馈，请求头 `Authorization`、响应头 `set-cookie` 等敏感字段显示 `[REDACTED]`，详情保留可展开的 `Request Body`。
- [ ] URL、异常与 Logcat 脱敏、发图 Base64 瘦身、正文截断及读取上限。JVM 单测已覆盖，待按需实机验证。
- [ ] 50 条满额淘汰、容量上限、启动合并与清空防复活。JVM 单测已覆盖，待按需实机验证。
- [ ] Logs 实时刷新、流式请求及普通文本日志仅驻内存，待按需实机验证。

---

## 16. 阶段 8.1（#20）：HTTP 日志显式来源分类与同轮归属展示（✅ 已完成）

- 提交 [`c5cac12`](https://github.com/whale-Liu24/rikkahub-keep/commit/c5cac12a5a09ffea61897862237004d3d432d037)。[Run #20](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/46170543387) 成功，工作流耗时 10m 22s，`build` 作业耗时 10m 17s。

### 改动摘要

- 在业务入口标注主对话、工具续轮、记忆整理、上下文压缩、标题和建议。共享的 OkHttp 请求构建助手仅用 `Request.tag` 传递追踪数据。覆盖 OpenAI Chat Completions / Responses、Claude、Gemini GenerateContent / Interactions，以及共享 Responses 构建器的 ChatGPT / Grok 账号端点。其他请求默认显示为系统。
- 对话首发、工具调用、审批恢复和中途压缩续接使用同一组 ID 与递增步骤。网络重试沿用同一步。记忆整理独立成组，多步沿用记忆类别。标题、建议、手动压缩与轮外自动压缩各自独立成组。
- Logs 默认显示全部，提供对话、记忆和其他筛选。卡片展示来源徽章、六位组短码、步骤、24 小时时间、模型、请求路径、已知请求体字节数、状态和耗时。续步用箭头及左侧细线标识。工具和成功加载的技能只记录名称，详情页显示完整组 ID 和元数据。
- 新 JSONL 字段均有缺省值，#19 记录可原地恢复。沿用现有脱敏、Base64 瘦身、50 条及 8 MiB 限制、清空代次和 `noBackupFilesDir` 路径。

### 新增文件

- `ai/src/main/java/me/rerere/ai/agent/RequestLogGroup.kt`
- `common/src/main/java/me/rerere/common/http/HttpRequestLogTrace.kt`

### 修改文件

- `ai/src/main/java/me/rerere/ai/agent/Agent.kt`
- `ai/src/main/java/me/rerere/ai/agent/AgentLoop.kt`
- `ai/src/main/java/me/rerere/ai/core/Tool.kt`
- `ai/src/main/java/me/rerere/ai/provider/Provider.kt`
- `ai/src/main/java/me/rerere/ai/provider/providers/claude/ClaudeProvider.kt`
- `ai/src/main/java/me/rerere/ai/provider/providers/google/GoogleProvider.kt`
- `ai/src/main/java/me/rerere/ai/provider/providers/google/InteractionsAPI.kt`
- `ai/src/main/java/me/rerere/ai/provider/providers/openai/ChatCompletionsAPI.kt`
- `ai/src/main/java/me/rerere/ai/provider/providers/openai/ResponseAPI.kt`
- `ai/src/main/java/me/rerere/ai/ui/Message.kt`
- `ai/src/main/java/me/rerere/ai/ui/UIMessagePart.kt`
- `ai/src/main/java/me/rerere/ai/util/Request.kt`
- `app/src/main/java/me/rerere/rikkahub/data/ai/ChatRequestFactory.kt`
- `app/src/main/java/me/rerere/rikkahub/data/ai/ConversationMetaGenerator.kt`
- `app/src/main/java/me/rerere/rikkahub/data/ai/HomeHttpLogSanitizer.kt`
- `app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt`
- `app/src/main/java/me/rerere/rikkahub/data/ai/RequestLoggingInterceptor.kt`
- `app/src/main/java/me/rerere/rikkahub/data/ai/UsageRecorder.kt`
- `app/src/main/java/me/rerere/rikkahub/data/ai/tools/SkillsTools.kt`
- `app/src/main/java/me/rerere/rikkahub/data/model/ConversationFork.kt`
- `app/src/main/java/me/rerere/rikkahub/service/ChatService.kt`
- `app/src/main/java/me/rerere/rikkahub/ui/pages/log/LogPage.kt`
- `app/src/main/res/values-zh-rTW/strings.xml`
- `app/src/main/res/values-zh/strings.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/test/java/me/rerere/rikkahub/data/ai/HomeHttpLogStoreTest.kt`
- `common/src/main/java/me/rerere/common/android/Logging.kt`
- `docs/HOME_LOG.md`

### 验收清单

- [x] 独立 JVM 核验通过 13 项日志回归测试，覆盖新旧 JSONL、请求 tag 隔离、工具与技能摘要、审批恢复、压缩续接和记忆整理步骤。
- [x] 现有 AgentLoop JVM 测试 24 项通过。AI Provider 源码通过独立 Kotlin 编译。Logs 页面通过独立 Kotlin / Compose 编译检查，新增英文、简体及繁体中文资源通过 AAPT2 编译。
- [x] Run #20 通过现有 CI 单测闸门、正式签名构建、APK 校验和产物上传。
- [x] 按真机反馈，#19 旧日志可兼容显示，来源兜底为系统，在「其他」筛选下可见。
- [x] 按真机反馈，主对话与工具续轮同轮分组，工具名摘要清晰。
- [x] 按真机反馈，顶部来源筛选条生效。
- [ ] 后台记忆整理、审批恢复及压缩分组待按需实机覆盖。标题、建议、技能摘要、重启后恢复、深浅主题及窄屏等分支待按需复核。

---

## 17. 阶段 8.2（#21）：OpenAI 兼容历史思考链回传三档控制（✅ 已完成）

- 提交 [`3a6a6b4`](https://github.com/whale-Liu24/rikkahub-keep/commit/3a6a6b498fc40157ba6f6a1686080fff2fc8d690)。[Run #21](https://github.com/whale-Liu24/rikkahub-keep/actions/runs/46176792181) 成功，工作流耗时 13m 26s，`build` 作业耗时 13m 21s。

### 改动摘要

- OpenAI 兼容供应商的「思考过程回传」提供全部保留、仅当前工具循环、不回传三档，配有英文、简体及繁体中文说明。配置保存时同步写入枚举和旧布尔值。旧配置保持原意，缺省或 `true` 为全部保留，`false` 为不回传。
- `AgentLoop` 在含已执行工具的当前助手消息续接模型时，把该消息 ID 放入内存参数。`expandNotices()` 拆出的助手分段沿用此 ID，合成通知与 `<time_reminder>` 沿用独立用户消息。普通对话首发与独立压缩请求没有活跃工具循环 ID。
- Chat Completions 按助手消息 ID 决定是否回传通用 `reasoning_content`、OpenRouter `reasoning_details` 和 Mistral `thinking`。保留历史正文、`tool_calls`、工具结果与 `tool_call_id`。活跃 ID 不进入出站 Header 或 JSON。Responses API、Claude 与 Gemini 沿用各自的协议。

### 改动文件

- `ai/src/main/java/me/rerere/ai/agent/AgentLoop.kt`
- `ai/src/main/java/me/rerere/ai/provider/Provider.kt`
- `ai/src/main/java/me/rerere/ai/provider/ProviderSetting.kt`
- `ai/src/main/java/me/rerere/ai/provider/providers/openai/ChatCompletionsAPI.kt`
- `ai/src/test/java/me/rerere/ai/provider/providers/openai/ChatCompletionsRequestMessageTest.kt`
- `app/src/main/java/me/rerere/rikkahub/ui/pages/setting/components/ProviderConfigure.kt`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values-zh/strings.xml`
- `app/src/main/res/values-zh-rTW/strings.xml`
- `app/src/test/java/me/rerere/rikkahub/data/ai/HomeHistoryReasoningTest.kt`
- `app/src/test/java/me/rerere/rikkahub/ui/components/richtext/HomeMarkdownNormalizerTest.kt`
- `docs/HOME_LOG.md`

### 验收清单

- [x] AI 模块通过独立 Kotlin 编译。新增回归及现有 AgentLoop、Chat Completions 消息测试共 43 项通过。
- [x] 独立 JUnit 运行现有 CI 筛选入口，7 项通过，包含 13 项 HTTP 日志回归与 4 项思考回传回归。
- [x] OpenAI 设置表单通过针对性 Compose 编译，英文、简体及繁体中文资源通过 AAPT2 编译与独立链接。
- [x] Run #21 通过现有 CI 单测闸门、签名预检、正式签名构建、APK 校验和产物上传。
- [x] 按真机验收反馈，`CURRENT_TURN_ONLY` 下普通多轮历史助手消息不再携带 `reasoning_content`。
- [x] 按真机验收反馈，当前活跃工具循环完整保留 `reasoning_content` 与工具调用、调用 ID 和结果的配对。
- [x] 按真机验收反馈，输入显著瘦身，续轮正常命中缓存。
- [ ] 旧供应商配置迁移、三档重启保留、三套文案与深浅主题待按需复核。
- [ ] DeepSeek、OpenRouter、Mistral 等未实测供应商待按需复核。通知插入、审批恢复、压缩续接及 Responses API、Claude、Gemini 的协议待按需复核。
- [ ] 阶段 7 与 8.1 的日志开关、脱敏、50 条持久化、来源及同轮分组待按需回归。

---

## 18. 阶段 8.3（#22）：开放硬编码记忆与压缩内置提示词编辑入口（⏳ 待 #22 验收）

### 改动摘要

- 「模型设置 → 提示词」新增中、繁、英三语的「记忆与压缩内置提示词」分组。五项分别编辑主对话记忆规则、共享记忆格式、后台整理主体、手动全库整理附加规则及上下文压缩模板。各项显示默认或已自定义，打开默认项即预填官方正文。保存空白或原样默认正文、点击恢复默认时均清空对应覆盖值。
- 五项覆盖写入独立 DataStore JSON 字段。旧设置缺少该字段时采用五项默认值。保存后后续请求读取最新配置。
- 主对话的记忆外壳、版本属性及记忆清单，整理输入的对话标签和全库整理的删除工具权限，压缩的语言、中途续写及本次附加指令继续由代码生成。空覆盖的默认输出与原始文本逐字节一致。
- 新增 JVM 提示词回归，挂接现有 `HomeMarkdownNormalizerTest` CI 筛选入口。

### 新增文件

- `app/src/main/java/me/rerere/rikkahub/data/ai/prompts/HomeBuiltinPrompts.kt`
- `app/src/test/java/me/rerere/rikkahub/data/ai/HomeBuiltinPromptsTest.kt`

### 修改文件

- `app/src/main/java/me/rerere/rikkahub/data/ai/ChatRequestFactory.kt`
- `app/src/main/java/me/rerere/rikkahub/data/ai/MemoryConsolidator.kt`
- `app/src/main/java/me/rerere/rikkahub/data/ai/prompts/MemoryPrompts.kt`
- `app/src/main/java/me/rerere/rikkahub/data/ai/prompts/CompressPrompt.kt`
- `app/src/main/java/me/rerere/rikkahub/data/datastore/Settings.kt`
- `app/src/main/java/me/rerere/rikkahub/data/datastore/SettingsFields.kt`
- `app/src/main/java/me/rerere/rikkahub/data/datastore/PreferencesStore.kt`
- `app/src/main/java/me/rerere/rikkahub/service/ChatService.kt`
- `app/src/main/java/me/rerere/rikkahub/ui/pages/setting/SettingModelPromptPage.kt`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values-zh/strings.xml`
- `app/src/main/res/values-zh-rTW/strings.xml`
- `app/src/test/java/me/rerere/rikkahub/ui/components/richtext/HomeMarkdownNormalizerTest.kt`
- `docs/HOME_LOG.md`

### 验收清单

- [x] 独立 JVM 核验通过 13 项，包含 7 项新增回归、5 项既有记忆提示词测试、1 项与修改前默认输出的逐字节对照。
- [x] 提示词设置页通过针对性 Kotlin / Compose 编译。新增 15 个字符串键在英文、简体和繁体中文下均通过 AAPT2 编译与链接。
- [x] 本地 Gradle 的 GithubDebug Kotlin 编译、资源处理与现有 CI 筛选入口通过，入口报告 8 项通过。网页静态资源用现有复制脚本通过 Node 单独生成。
- [ ] Run #22 通过现有 CI 单测闸门、签名预检、正式签名构建、APK 校验和产物上传。
- [ ] 覆盖安装 #21，确认五项初始显示「默认」，点开预填官方正文。保存修改后核对状态与重启持久化，分别用空白、原样默认文本和「恢复默认」验证回退。
- [ ] 在深炭灰暗色和浅色主题下，用简体、繁体和英文核对说明、状态、长文本滚动及键盘弹起时的编辑和保存。复核翻译、标题、建议和 OCR 四项原有操作。
- [ ] 用合成会话核对主对话的两项规则替换、`<memory_system>`、`<profile>`、`<preferences>`、`<memory_listing>`、`<memory_format>` 与版本属性。
- [ ] 用合成会话核对自动整理、手动全库整理、共享格式、`<conversation>`、`<recent_context>` 和 `<new_turns>`。核对仅全库整理具有删除工具。
- [ ] 核对手动压缩、轮外自动压缩和中途压缩，确认语言、续写和本次补充指令在对应模式下保留。按需回归 #21 思考回传、HTTP 日志及前期真机验收项。

### 收尾待办

- [ ] 确认 Home 的历史记录、覆盖更新和本轮功能全部稳定后，卸载旧版 3.1.1 `[开发模式]`。
