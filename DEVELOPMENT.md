# Fluorite 开发指南

## 在隔离设备上验证

在 Vivy 源码工程的会话里给出仓库链接与目标。检查实际读取的提交、当前宿主、已安装主题与待处理的改动。存在冲突时先适配并复测，不能把读取成功当作已经安装。取消系统更新后应保留原版本与可重试的草稿。

## 继续改，或恢复默认

直接在 Vivy 工程会话说出想要的效果，例如「保留舞台背景，减弱输入框的光线」。萤石页也能复制修改请求，需在会话中发送才会开始工作。

恢复时，在原工程会话请 Agent **撤回主题并保留其他改动**。如果之后改过同一处，先审阅合并结果，再编译和确认安装。主题没有即时切换开关。

## 适配自己的工程

先看 [Vivy 官方 Skill 契约](https://github.com/a1623040547-source/Vivy/blob/275d222dfe61afbf011f9e8401dd3a52632630d8/ARCHITECTURE.md#skill-的两个使用面)（601 基线），再看[主题设计](design/README.md)和[开发约定](AGENTS.md)。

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
