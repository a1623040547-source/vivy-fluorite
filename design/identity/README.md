# Fluorite · 聚光

![开屏、图形切面与三种桌面遮罩，取自矢量源稿的排版预览](identity.png)

从[官方主视觉](https://vivy-portal.com/ogp.jpg)里取舞台冷光汇聚的方向，从[角色介绍](https://vivy-portal.com/character/)里取歌声面向听众的含义。两束光组成 V，中间悬起一颗独立晶体。曾考虑以波形代替中线，但缩到桌面尺寸容易读成录音工具。最终让唱出的声音体现为张开的轮廓。图形独立绘制，没有使用角色画、原作字标、音乐或网页素材。

## 在应用里使用

仅叠加本目录的 `android/` 树。桌面用深底亮面，进入工作区沿用同一轮廓，亮底深面接上正文。保留 Vivy 名称、Sing my pleasure 原句、现有开屏对齐及淡出。无需额外停留或下载字体。上图为排版示意，右侧英文图注仅用于此图，系统字体与主题色以设备为准。

|用途|前景 / 底色|对比|
|---|---|---|
|正文、普通操作|11233F / F4F8FC|14.73∶1|
|补充信息|4C627B / F4F8FC|5.89∶1|
|主动作|FFFFFF / 1558A7|7.03∶1|
|选中，结合勾选或字重|1558A7 / DDEEFF|5.94∶1|
|有效信号，结合状态文字|007482 / F4F8FC|5.15∶1|
|错误，结合原因和下一步|B62D4A / F4F8FC|5.68∶1|

白色作近景。CBDCEB 只分层，不独立表达输入边界。聚光色 55E4E6 留在深色标记，6862BF 只作晶体切面或次焦点，在选中底上不作小字。正文与动作仍靠位置、字重、形状区分。以上按 [WCAG 相对亮度](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html) 计算静态色，不包含系统透明叠层。

## 复验

从本目录运行 `python3 check.py /path/to/vivy /path/to/android-sdk`。脚本用临时副本叠加 6 项资源，验证 [adaptive icon](https://developer.android.com/develop/ui/compose/system/icon_design_adaptive) 108 画板中心 66 安全区、[系统开屏](https://developer.android.com/develop/ui/views/launch/splash-screen) 288dp 内 192dp 安全区、标记范围及恢复布局索引，使用 AAPT2 36.0.0 编译链接。项目中的 v26、v33 图标定义和 v31 主题继续生效。仍需集成包验证真机桌面、启动与工作区恢复、动态字体、手机端再编译。
