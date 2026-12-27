# 萤石 · Fluorite

Vivy 的独立外部主题。静态肖像只在空会话出现，深蓝舞台、瓷白切面和青色光线继续用于消息、导航和操作反馈。无音乐。主题通过项目源码生效，保留自己的原生页面、资源、工具和设计方法。

<img width="210" src="design/examples/home.jpg" alt="空会话"> <img width="210" src="design/examples/stage.jpg" alt="萤石应用空间"> <img width="210" src="design/examples/glow.jpg" alt="对话预览">

## 在手机上使用

1. **第一次安装**　打开 Vivy 根工程，选择完全访问的空闲执行会话。进入技能 → Skill Creator → 导入 → 选择文件，选择 `dist/fluorite.patch.txt`。核对来源和宿主差异，信任后才编译。更新当前 Vivy 需要 Android 确认。此仓库私有，公开 GitHub 搜索无权读取它。
2. **继续改造**　打开萤石查看已安装版本和光效演示。页面提供复制需求的操作，复制本身不会改动应用。也可以在工程会话直接提出想改的地方，让 Agent 依据实际代码开发、验证和更新，不必等待本仓发布。
3. **撤回**　保留原始工程和实际应用的差异。在会话说明要恢复默认外观并保留其他改动。若没有后续重叠修改，可附上原差异要求核对后反向应用，重新编译成更高版本并确认安装。若其它能力也修改了这些文件，需要逐处合并。没有运行时主题开关、自动跟随宿主或一键撤回。

**版本提醒**　511 的对话工具先检查再请求安装时可能停在未签名。已在宿主候选 519 上复测同一份 1.4.5 附件，可进入 Android 更新确认。取消后以设备实际版本为准，先核对已有草稿，不要重复套用。1.5.0 在 519 上验证了源码升级和撤回，实际安装见[设备记录](tasks/verification.md)。

## 开发与复核

视觉设计在 [design](design/README.md)，实现分工与工程适配见 [AGENTS.md](AGENTS.md)。[导入与并存](tasks/architecture.md) 说明冲突和权限边界，[设备记录](tasks/verification.md) 区分真实安装、受控工具与尚未验证的范围。

需要 Python 3.9+、Git 和本地 Vivy 源仓库。不要把 APK、密钥或使用者的工程加入本仓。

```sh
python3 tools/package.py ../vivy --check
python3 tools/test_package.py ../vivy
python3 tools/test_adapt.py base.apk
python3 tools/check_embedded.py base.apk themed.apk --restored restored.apk
```

`package.py` 从 c1b67dd 重建，去掉 --check 才写发行文件。保留 bea54c1 用于默认 511 的回归。对同一原始宿主的已知主题修订，`tools/increment.py ../vivy 上次主题提交 输出文件` 可生成差量。

针对不同工程，以下命令只产生供开发者审阅的 Git 差异，**不要将其作为 Creator 首装包**。base 是创作时的未修改宿主，current 是目标已安装应用。只有 current 已包含旧版时才传 --previous，传入当初实际采用的主题差异，且须能在 base 上复原。对有个人适配的旧版，应以对应的原始工程和本次重做的源为准。

```sh
python3 tools/adapt.py base.apk current.apk review.patch
python3 tools/adapt.py base.apk current.apk upgrade.patch --previous installed.patch
python3 tools/adapt.py base.apk current.apk removal.patch --previous installed.patch --remove
```

工具对文件做三方比较，分别处理项目绑定、文本合并和二进制冲突。冲突时报告路径，不写出部分差异。它看不到尚未打包的工作副本，必须在实际工程复查差异、编译和测试。视觉与交互冲突仍需按当前任务判断。
