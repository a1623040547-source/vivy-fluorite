# Fluorite 开发指南

## 在隔离设备上复现本地导入

主题会修改 Vivy 的界面源码，并在手机上编译一次更新。**请先保存自己的改动，保留本次使用的文件。**

1. 从仓库下载[原始导入文件](dist/fluorite.patch.txt)，保存为文本文件，避免复制网页中的内容。
2. 在 Vivy 自身工程中打开一个空闲的执行会话。确认已有完全访问权限，进入 **Skills → Skill Creator → 导入 → 选择文件**。
3. 核对 Fluorite 版本与源码差异，确认信任后开始构建。首次更新时，Android 可能先询问是否允许 Vivy 安装应用。允许后返回，再在系统更新界面确认。
4. 重新打开 Vivy，在萤石页面查看已安装版本，预览对话效果。

无需手动保存 APK。可在来源授权或更新确认时取消，手机仍运行原版本。再次尝试前先查看已有草稿。

## 继续改，或恢复默认

直接在 Vivy 工程会话说出想要的效果，例如「保留舞台背景，减弱输入框的光线」。萤石页也能复制修改请求，需在会话中发送才会开始工作。

恢复时，把实际使用的导入文件附在工程会话里，请 Agent **撤回主题并保留其他改动**。如果之后改过同一处，先审阅合并结果，再编译和确认安装。主题没有即时切换开关。

## 适配自己的工程

先看 [Vivy 官方 Skill 契约](https://github.com/a1623040547-source/Vivy/blob/be9247de139eb3f7fc3795fabe4fb0e3474c2f29/ARCHITECTURE.md#skill-的两个使用面)（521 基线，需仓库访问权限），再看[主题设计](design/README.md)和[开发约定](AGENTS.md)。

主题有独立的[清单](application/skills/fluorite/skill.json)、原生页面、美术和适配说明。导入文件是一次构建成果。宿主或其他 Skill 改变后，可以从实际工程继续开发，无需等上游发布。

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

[查看安装、升级和撤回记录](tasks/verification.md)
