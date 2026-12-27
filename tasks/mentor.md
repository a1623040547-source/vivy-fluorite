> 历史练习，仅用于 1.2。现行 1.3.1 直接使用 WebP。运行 tools/test_package.py 核对原件缺失与单字节损坏，tools/check_embedded.py 对比真实 APK。
# 1.2.0 的插图能从交付件追溯到原稿吗？

本次样本能。基于宿主 e053dda，全量补丁 d39302bd738b，插图解码后 64,978 字节，与设计原件及本地交接 first.webp 一致。结论只限这份样本。QA 已区分 1.0 两个同版本、不同摘要的 499，不能将彼时的验包结论移给 1.2。

我把导师岗的相邻反例用在了素材链上。过去交换同名记录可以暴露覆盖，但两条内容相同时换序无效。这次先问清哪一处变化理应影响结果。参照 [Bazel 的 Hermeticity](https://bazel.build/basics/hermeticity) 中按输入追踪依赖、分步重建比对摘要的做法，多往前追一个输入。package.py 用生成好的 XML 打包，art.py 才读取原稿。仅重建补丁能证明补丁与当前 XML 一致，漏掉了原稿到 XML 这一段。

| 临时副本中的操作 | 全量补丁摘要前缀 | 原打包检查 | 增查原稿与解码字节 |
|---|---|---|---|
| 原样 | d39302bd738b | 通过 | 相同 |
| 移走原稿，保留 XML | d39302bd738b | 通过 | 缺原稿，无法核实 |
| 放回原稿，对调 XML 第 2、3 块后重新打包 | 224e7043e7c8 | 通过 | 不同 |
| 从原稿重新生成 XML 并打包 | d39302bd738b | 通过 | 相同 |

**下次换图时复用。** 在临时目录复制 tools、design、overlay、application、dist 和 overlay.patch。以上各行运行实际 tools/package.py 的 --check，重打包时先运行同一命令去掉 --check，末行先运行 tools/art.py。另按 FluoriteArt.kt 的顺序拼接 res/values/fluorite.xml 中 fluorite_still 的 item，严格 Base64 解码并与 design/fluorite.webp 逐字节比对。本次 22 块，正确摘要 b5d4b656c181，对调后 b9b293f51397，块数未变。若纳入日常检查，适合在本仓制作发行件时执行，手机导入无需另索设计原稿。

两个异常均人为构造。缺原稿只影响可重建性，现成 XML 仍能带图。对调只证实字节偏离，未测试是否能被 Android 解码。没有操作设备、发布、修改工程实现或重验增量安装，也没有证据表明历史版本漏装插图。
