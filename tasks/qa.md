# Fluorite 1.0.0 · 独立离线核验

基于 Vivy e053dda 的 498，在临时目录解出 Git 快照，应用 32264 字节补丁，再用原 498 的源码清单与实际文件差异生成预期集合。未借用制包过程的工作树。检查前后 Vivy dev 与 HEAD 均为 e053dda，工作区干净。

| 产物 | 字节 | SHA-256 |
|---|---:|---|
| 498 基准 | 136464314 | 156330a7a73eb4ad67550246d4a8ddbc0e4e4c590c952b2eeadd71b921c92913 |
| 外部补丁 | 32264 | daf8608e1af503fcf4198e9701eba620c23de6dcc3806b85e0ff057a97dadef4 |
| Gradle 499 | 136472938 | 56bef07d9e583a0d6e4fb9fc52024e1e52e934f4b94c6c6d196379500d2b39b0 |
| 手机编译 499 | 139877383 | 9291331d45a2932098b6b18ae2b649ab62283cff0553c898a3544cb2d9a00890 |

- 498 的 254 项与 Git 一致。两个 499 的 260 项均逐字节匹配预期。变化共 19 项，含 4 项外部 Skill 源文件、工程绑定、视觉和转场资源及宿主界面。外部 Skill 文件与独立仓一致。没有额外内嵌源码变化。ZIP 条目及清单解码键无重复。交换顺序和转义同名的负样本均被拒绝。
- 三包均经 apksigner 验证，app.vivy.android.dev，版本名 1.0.0，证书 SHA-256 为 b3e4551bee3a815fee6ccde8167b6058df6d8c27d78d7604ea32de6cede1ee9c。权限仅 INTERNET 和 REQUEST_INSTALL_PACKAGES。两个 499 编译产物字节不同，不能按相同版本号代替摘要。
- 干净快照可应用，重复应用被拒且不改变文件，反向应用后全部文件与原快照一致。已存在工程绑定、已修改 screen.json 目标内容、已有同名技能清单三种冲突各自拒绝，未产生部分写入。已有其他绑定的项目不能直接套用这份新增绑定文件的补丁，导入时须保留本地配置。
- 仅证明本地 Git 应用行为及交付包、内嵌源码身份。不证明二进制可复现、用户实际入口安装、运行时交互、公开仓发现、设备事务回滚或跨版本更新。

复跑位置为 dev-team/runs/fluorite，加载同目录 env 后执行 python3 qa/verify.py。结果见 qa/check2.log 和 qa/permissions.log。

## 1.3.1 · Creator 文件与 Git 导入复测

同为 1.3.1 的两个提交结果不同。初稿 09574b7 的技能清单为 1.3.1，但补丁仍绑定 1.3.0。两个宿主、两种来源均在 SkillImport.java 第 86 行拒绝，输入源码不变。该补丁 SHA-256 为 ba34141855f023160e1c9aa4ac84b0f0cb4c03c361ec1657a47960a26a46903f，不可交付。

修订 2e13561 从唯一清单生成绑定，补丁 SHA-256 为 c934f562f6a7ef193dc7a09a4c581c27db385feaa646a73e21586dfb59bc8407。逐一比对两个宿主的 seed 与工作区文件后，编译调用各自的 SkillImport.patch 和 SkillRepository.prepare。

| 宿主 | 基准 → 预期项数 | 文件与 Git | 重复导入 |
|---|---:|---|---|
| Creator f104a7f | 259 → 266 | 同一 20 项 | 已有 WebP，通用冲突 |
| host 5974b3f | 262 → 269 | 同一 20 项 | 明确返回 existing |

两个宿主的所有变更均与各自 Git 快照独立应用补丁所得字节相同，含 WebP。其他技能版本绑定和禁用项保留。目标禁用、版本冲突、同段本地编辑、重复导入均拒绝，不改输入。Git 目录截断及清单与发行包不符亦拒绝。重复导入不能替代版本升级。

在 dev-team/runs/fluorite/qa/creator 运行 python3 compare131.py creator 2e13561 或将 creator 改为 host，替换末参为 09574b7 可复现原拒绝。四份记录为 131-{creator,host}-{block,pass}.log。使用外部仓真实提交、树、blob 在本地构造 Fetch 响应，非公网访问。仅测导入预审，未测试 Android 选择器、实际写入、编译安装或 UI，未修改宿主。

## 1.3.2 · 2778209 双入口复测

正式检查对象为本地提交 277820903741c969aea5d966d7abaa156871d349，补丁 SHA-256 为 531e1035c8886538e5abd0edd79a71d4ff55fee4d7c0778e453a9ce1087dda86。Creator f104a7f（259 → 266 项）和 Build 504 宿主 905a9e4（262 → 269 项）均通过。504 APK 的 assets/source.json 与测试 seed 逐字节一致。

- 文件入口与本地 Git 对象驱动的仓库入口得到相同 20 项变更。各自对照宿主提交独立应用补丁，含 WebP 的全部变更字节一致。
- 其他版本绑定及禁用项保留。重复导入、目标被禁用、版本冲突和同段编辑均拒绝且输入不变。504 能区分已存在的图像，Creator 分支仅报通用冲突。Git 目录截断、清单与补丁漂移均拒绝。
- 当前 Skills 按显示名、ID 和当前语言描述匹配。核对新版英文描述含 theme，中文描述含主题。未验证跨语言搜索、实机点击或气泡视觉。本轮为离线导入预审，未连接公网、提交草稿、安装或操作设备。

复跑同上目录，执行 python3 compare131.py creator 2778209 和 python3 compare131.py host 2778209。证据为 132-creator.log、132-host.log。

## 1.4.5 双基线与增量

独立核对基于 e2d5617，验证材料留在本地 runs/fluorite/qa/145。510 和 511 默认宿主各自提取的 266 项均对应 c1b67dd 与 bea54c1。每个基准的文件及离线 Git 均接受同一份 148822 字节补丁，变更 26 项，重复导入拒绝。分别撤回还原全部 266 项。曾经安装过 1.4.4 的基准（默认 510 的派生 511）只需 4495 字节差量，涉及 6 项，结果与全量一致。冲突保护和反向源恢复通过。未在公开 Git 仓库推送或线上调用。

# 发布宿主 511 → Fluorite 1.4.5 独立核查

仅复核既有文件、日志和 13 张截图。未操作设备、修改工程或重新签名。

## 产物
- 默认 Vivy-1.0.0-511.apk（bea54c1，基线见 511.log）136550798 B，SHA-256 020b33d95adf1afed5a77e6256102b182e2dc3e8b37f11aa777e327090286c55。
- from511.apk（导出名 Vivy-512.apk）140110936 B，SHA-256 2a9290880a89b615500cf7c7ba98e71a215a55899b0d6fac69c002221e3d064a，与 save511.log 大小和摘要一致。
- aapt / apksigner 复核均为 app.vivy.android.dev 1.0.0，511 → 512，证书 SHA-256 b3e4551bee3a815fee6ccde8167b6058df6d8c27d78d7604ea32de6cede1ee9c，签名验证通过，声明权限一致。
- 以默认包 assets/source.json 266 项还原至临时目录，应用外部工程 e2d5617 的 dist/fluorite.patch.txt（SHA-256 55c7c4a3fcb971dc700f44323024201a2909acba07ffb98fb68398bb614ae560）。26 项变化，结果 273 项与 512 内嵌源码逐项相同，包含 WebP 及 fluorite 1.4.5 注册。反向应用恢复 266 项。该比对证明内嵌源码对应，未验证可复现二进制构建。

## 入口和热更新边界
- views 下 creator / import / review / terms / cancel / reviewAgain / trust（后缀 511.png）显示文件入口、补丁摘要、宿主改动提示、取消回到导入，再选同版。两次条款截图均未勾选，未截到实际勾选瞬间。
- build 显示 Kotlin 和 Compose 编译，public 为系统安装来源设置，开关关闭。return 显示安装停止、草稿已存，workspace 当前为 Vivy source，ret 仍显示 Building update 1m27s。不能据此认定 Creator 已完成安装或状态正确收尾。
- exportFrom 为独立附件会话，明确仅导出 140.1 MB。save511.log 显示辅助 Streamed Install 成功。未验证普通系统确认安装、实际运行效果、数据保留或真机体验。主题改动需要重编译和安装，源码撤回同理，不能宣称运行中热切换。

## 宿主异常另列
crash511.txt 于 12-27 23:31:58.819 记录 PID 2035 主线程 Compose LazyList 重复键 2/message/0。栈 R8 map ID ac39c30d53d48a80c42cf331fc918f2f11079f6dcc304c392e093bf411e4b8ab 命中默认 511 classes.dex，在导出 512 各 DEX 未命中。故此次崩溃属于默认宿主运行阶段，不能据此认定为已安装主题导致。两包 ConversationUI.kt 均用 "$seq/message/$index"，重复数据来源未知，512 未证明已修复。建议宿主单独复测取消安装后返回会话及消息恢复。
