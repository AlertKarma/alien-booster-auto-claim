# 小米 HyperOS 适配说明

本仓库基于上游 [caiyuxinghai/alien-booster-auto-claim](https://github.com/caiyuxinghai/alien-booster-auto-claim) 的 `0.14.6` 版本，增加对小米 HyperOS 的兼容修改。

## 适配设备

- Xiaomi 23113RKC6C（vermeer）
- Android 17 / HyperOS
- 目标应用：`com.etalien.booster`（外星仔加速器 3.18.10）
- 助手包名：`com.alienbooster.claimer`

## 问题与根因

在 HyperOS 上，完整助手创建虚拟屏后，`dumpsys window displays` 会把虚拟屏段落和主屏段落拼进同一个换行块，主屏的 `Display: mDisplayId=0` 不在行首。原解析器使用行首锚点匹配，读不到主屏状态，任务启动即暂停：

```text
DUAL_STATUS ERROR -1 -1 主屏状态无法核对，已暂停
```

## 修改内容

修改文件：`mobile/phonehelper/PhoneBatch.java`

1. 读取 `dumpsys window displays` 后先把孤立的 `\r` 规范成 `\n`。
2. `DISPLAY` 正则去掉行首锚点，允许 `Display: mDisplayId=...` 出现在拼接行中间。
3. 同一行出现多个 display 头时逐个登记。
4. 解析失败时输出精简的 `DUAL_DIAG FOCUS_FAIL` 上下文，便于继续适配其他 ROM。

仅修改了后台助手的显示焦点解析，没有修改目标应用，没有改动奖励接口。

## 适配版 APK

适配版 APK 放在 GitHub Releases：

- 发布页：<https://github.com/AlertKarma/alien-booster-auto-claim/releases/tag/v0.14.6-xiaomi.1>
- APK：`alien-booster-claimer-0.14.6-xiaomi.apk`
- SHA256：`7398c9ebce94d8dfc5c1b07d9136cc74d9a3e19d05a634f6e98181cbd8261851`

APK 由官方 `0.14.6` 安装包替换 `assets/helper/dual-helper.jar` 后，使用本地调试证书重新签名（APK Signature Scheme v2/v3）。后续升级需使用同一签名证书。

## 实测结果

真机使用“完整助手 → 后台 → 仅主号 → 只跑 1 条”：

| 轮次 | 广告前 | 广告后 | 结果 |
| --- | --- | --- | --- |
| 1 | 8/21 | 9/21 | 试跑 1 条已确认到账 |
| 2 | 9/21 | 10/21 | 试跑 1 条已确认到账 |
| 3（适配版 APK 重装并恢复数据后） | 10/21 | 11/21 | 试跑 1 条已确认到账 |

目标应用当前进度：阶段一 `9/9`，阶段二 `2/3`，加油包待解锁，合计 `11/21`。

## 使用说明

1. 安装 APK。
2. 打开“外星仔领时长”，在“领取”页选择“完整助手 → 后台 → 仅主号”。
3. 首次使用需在“设置 → 助手维护 → 手机配对”完成无线调试配对，并启动助手。
4. 在 HyperOS 上建议保持“关闭下载安装保护”开启，否则目标应用安装权限为默认时完整助手会暂停。
5. 点“开始 / 继续”运行。助手离线时在“设置 → 助手维护”里点“启动助手”。

## 已知限制

- 本次只适配了“完整助手”路线。
- “无障碍主屏”模式仍未适配：MIUI 的应用信息页为 `com.miui.securitycenter/com.miui.appmanager.ApplicationsDetailsActivity`，结束运行控件为 `com.miui.securitycenter:id/action_menu_item_child_text`，原代码仍按 `com.android.settings:id/right_button` 查找，会超时暂停。
- 完整助手依赖手机本机无线调试配对；配对丢失时需要重新配对。