# 1.5.0 · 独立复核

设备导出物逐项复核通过。另对默认 514 与 515 的内嵌源码离线验证正反应用，266 → 274 → 266，未在这两个默认版上实装。不同 Skill 修改同一处的冲突需人工或 Agent 处理。适配工具复测覆盖未改动的原生依赖缺失，不能只检查发生变化的文件。

## Fluorite 1.4.5 正向安装与撤回复核

独立离线核对 VivyVault 留档。判定为 511 → 512 → 513 两次系统更新有证据，原会话取消后直接重试未通过。未操作设备，未使用另一条导出流程的 from511.apk。

## 系统交互

- 首次导入审阅取消，firstCancel 返回文件选择。重新选择后进入编译，public511、sourceOn 显示 Android 安装来源开关由关变开，prompt1 出现 Vivy 的系统更新确认。stableCancel 显示安装停止、草稿已保存，同时上方 Building update 计时仍在增长。retryBuild.log、reenterOutput.log 均提示需空闲执行会话，提示在屏幕底端截断。不能称取消后原会话无障碍重试。
- again.sh 和 again.log 记录新建会话、从 Creator 重选同一文件、编译打包。themePrompt 显示系统更新，themeLaunch 显示同一导入消息、主题及安装检查通过。actual512 来自 extract.sh 对已安装包的提取。
- reverse.sh、restore.py 和 restore.log 记录受控模型经会话附件校验补丁摘要、反向检查与应用、正向可应用检查、调用 install_update。restoredPrompt 为第二次确认，restoredResult、restoredLaunch 保留撤回请求并恢复默认界面。工具回执 512 → 513 为 verified，checksPassed 为真，摘要与 actual513 一致。未执行外部副作用验证。未证明真实云模型自主撤回，也没有 Creator 一键卸载或免重装热切换证据。
- 两次 accept.py 均在旧版本断言后匹配 packageinstaller 的 Update 按钮，由自动化点击并轮询新版本。512、513 的 firstInstallTime 同为 2026-12-27 16:35:55，更新时间分别为 23:44:24、23:46:54。可见会话延续，不能据此保证所有数据无损。此次目录未见 510 升 511 前后的独立版本记录，511 由安装脚本前置断言确认。安装来源授权终态须另查，不能从 Manifest 判断。

## 独立产物比对

以 ../host500 下发布 511 的 assets/source.json 解码至临时目录，执行 git apply --no-index 正向应用本目录补丁，逐文件比较含二进制的内容及完整路径集合。补丁 148822 字节，SHA-256 为 55c7c4a3fcb971dc700f44323024201a2909acba07ffb98fb68398bb614ae560。

|包|字节|SHA-256|内嵌源码|
|---|---:|---|---|
|默认 511|136550798|020b33d95adf1afed5a77e6256102b182e2dc3e8b37f11aa777e327090286c55|266 项基线|
|actual512|140110936|4658b7ac48855c26f0fe5892f946a82ecb1a01ac68401e538f9cd27dcad2a22b|273 项与补丁结果完全相同，和默认版不同|
|actual513|139955207|09f82e5f8b3156f762cb584d1926119dd64e7e7333b1475064acd5b412ad8fa7|266 项与默认版完全相同，和主题版不同|

aapt 与 apksigner 复核三包均为 app.vivy.android.dev 1.0.0，版本码依次递增，签名证书 SHA-256 均为 b3e4551bee3a815fee6ccde8167b6058df6d8c27d78d7604ea32de6cede1ee9c。声明权限均为 INTERNET、REQUEST_INSTALL_PACKAGES、FOREGROUND_SERVICE、FOREGROUND_SERVICE_DATA_SYNC。恢复的是源码与所见前台样式，513 并非 511 的逐字节副本。

## 补查系统会话

sessions.log 按 Session ID 去重（721152631 重复记录只计一次）。1467098553、128467527 由 shell UID 2000 发起，成功安装体积与发布 510、511 分别一致（136550134、136550798 B），history.log 同期有两次 Vivy 安装路径变化。支持以辅助安装搭建 510 → 511 基线，但缺少 510 当时的直接版本读数。

之后三次均由 app.vivy.android.dev 发起且 requireUserAction=REQUIRED。721152631 未确认、状态 -115，1655164098 与 785917993 均 mPermissionsManuallyAccepted=true、mFinalStatus=1，体积分别匹配实提 512、513。与截图和版本记录一致，确有一次取消和两次系统界面确认，确认输入由测试自动化完成。

补录 versions.log 的四个文件版本和体积均与独立 aapt 和 stat 结果吻合。系统来源开关关闭待另行复核。

## 补充证据边界

1.4.5 文件完整性与角色职责由不同实例复核。独立还原默认 510 与 511 后核对 Git 清单和文件来源，二者均接受 26 项差异，重复导入被拒绝，已有编辑与冲突不会被强制替换。原生 Git 分发测试使用本地 Git 对象。公开的资料型 SKILL.md 另行验证，不与当时的私有主题混记。
