# 萤石 · Fluorite 1.4.4
独立的 Vivy 外部主题。聊天用深蓝舞台衬托瓷白切面，导航和输入用青色光线标出当前焦点，新会话展示一幅静态肖像。技能空间可预览本地光效，Agent 可按需读取实际配色。无音乐。

## 第一次导入
打开支持二进制源码导入的 Vivy（本包基准为 Build 510，c1b67dd）。在 Vivy 自身根工程、完全访问、空闲执行会话中，进入技能 → Skill Creator → 从 GitHub 或文件导入 → 选择文件，选取 `dist/fluorite.patch.txt`。核对版本、来源与涉及的 20 项改动。仅在认可该源码与宿主权限后勾选信任并构建，由 Android 确认安装。此次会更新 Vivy 本身。不解压主题文件，不另装一个应用。

## 继续开发
新版本在安装后按工程发现，源码与清单随工程保留。修改已安装的工程时，在它自己的修订上生成增量。重新导入首次包会冲突，勿强行覆盖。若宿主不同，先对其实际源码重新检查。498 本身没有 Creator 的文件选择页。

## 源与交付
Python 3 和 Git。以含 c1b67dd 的 Vivy 本地仓库路径作为参数，执行 `python3 tools/package.py 路径 --check` 比对发行文件，去掉 --check 可重建。执行 `python3 tools/test_package.py 路径` 复核。清单决定技能 ID 与版本，打包时生成工程引用。Git 入口约定为 application/skills/fluorite/skill.json 与同一提交的 dist/fluorite.patch.txt。仓库未公开，实际使用文件入口。

工程维护者可以从包含历史的主题 Git 仓库执行 `python3 tools/increment.py Vivy仓库 同一宿主基线上的旧提交 输出文件`，生成当前提交相对旧版 的增量。它用于开发者在同一宿主基线的已安装工程中检查和演进，不应送进只接受初装的 Creator。旧主题依赖不同宿主时不要跨版本强套。输出路径已有文件时工具拒绝覆盖。
