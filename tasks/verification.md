# Verification

Use the [reproduction commands](../DEVELOPMENT.md) and [interaction checks](product.md). Compare the full embedded source set, including binary assets and bindings. Also verify the signing identity, installed version, retained conversation and cancellation behavior.

## Adaptation for Vivy 14b626c

The 1.0.0 source package keeps the existing artwork and adopts the host’s current navigation, chat hierarchy, media viewer and Skill actions. The isolated desktop Release Kotlin and Java compilation passed with both pinned host modules. Package checks and offline adaptation tests include a populated project binding and removal. The older emulator results below do not verify the current layout or installation. Check these on device before distribution.

## Earlier package

Fluorite 1.5.1 on Vivy `275d222` matched all 316 expected source entries. The emulator check covered installation, chat restoration, drawer, workspace, Skills and edition. Installation used test tooling. Autonomous import and physical-device self-update remain unverified for this combination.

## Regression references

An isolated Android 17 emulator ran an install and rollback of 1.5.0. Creator imported the package and a controlled model reversed it. Automation accepted system prompts. The restored source matched the original byte for byte. APK bytes differ across builds.

| Build | Source entries | APK SHA-256 |
| --- | ---: | --- |
| 521 base | 266 | `031afd6598aad69688f1aa09e73a2fc8cedbc30e9eec33f736c9e592e9743b4c` |
| 522 themed | 274 | `50e94615127a42a57d288c6411dd97379f71a69a8d6b4196d842c5a77cdca6d5` |
| 523 restored | 266 | `26c7a5110e35ae5542c8a61900398741c85f36857a536df65342124bccc6b625` |

The 1.5.0 patch SHA-256 was `064828711d850b732d23b88e0c98cdf1aa041ce31bd6f2c9a13b09de9cf79d77`. Source discovery at `f19e3d1` used a test bridge. The screenshot review confirmed distinct copy receipts, not clipboard contents or execution.

For the independent 1.4.5 checks, composition tests and original receipts, see the [archived evidence at afa5ff1](https://github.com/a1623040547-source/vivy-fluorite/tree/afa5ff1e0e75e2a987f7ad84dd90b2e3dbb7e571/tasks).
