# 桃账 Taoq Ledger

粉色系 Android 记账 App 初版，支持中文/English 切换、手动收入/支出/退款、语音识别录入、月度汇总，并通过 GitHub Actions 云端构建 APK。

## Build APK

Push this project to GitHub. Actions builds a debug APK at `app/build/outputs/apk/debug/app-debug.apk`; download it from the workflow run's Artifacts section.

## Scope of this first build

- Records are stored in memory for this starter build and reset when the app process exits.
- Refunds are recorded as a separate positive entry and added back to the displayed balance; linking to the original purchase and persistent storage remain future work.
- Android does not expose other apps' screens to ordinary apps. Automatic notification capture, app widget, persistent database, and daily/monthly history reports require further implementation and permissions.
- Voice entry uses the device speech recognition provider and suggests the first number it hears.
