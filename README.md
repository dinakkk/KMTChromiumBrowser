# KMT Chromium Browser（中華民國國民瀏覽器）

輕量的 Android / Windows 11 主題瀏覽器。保留青天白日旗、孫中山肖像與「天下為公」，介面採用 Material Design 1 的深藍工具列、琥珀色強調色、2dp 圓角卡片、浮動標籤與點按回饋。

## 下載與版本

目前版本為 **v4.1.0**。首頁背景為國民黨藍（#000094），白日標誌持續旋轉，每 16 秒一圈。

| 平台 | 下載 | 使用方式 |
| --- | --- | --- |
| Android 6+ 通用包 | [KMT-Android-universal.apk](https://github.com/dinakkk/KMTChromiumBrowser/releases/download/v4.1.0/KMT-Android-universal.apk) | 安裝 APK，支援 ARMv7 / ARM64 / x86_64 |
| Windows 11 x64 | [KMT-Windows11-x64.zip](https://github.com/dinakkk/KMTChromiumBrowser/releases/download/v4.1.0/KMT-Windows11-x64.zip) | 完整解壓後執行 KmtBrowser.exe |
| Windows 11 ARM64 | [KMT-Windows11-ARM64.zip](https://github.com/dinakkk/KMTChromiumBrowser/releases/download/v4.1.0/KMT-Windows11-ARM64.zip) | 完整解壓後執行 KmtBrowser.exe |

查看 [v4.1.0 Release 與更新說明](https://github.com/dinakkk/KMTChromiumBrowser/releases/tag/v4.1.0)、[SHA-256 校驗檔](https://github.com/dinakkk/KMTChromiumBrowser/releases/download/v4.1.0/SHA256SUMS.txt) 或 [歷史版本](https://github.com/dinakkk/KMTChromiumBrowser/releases)。Android APK 使用開發測試簽章；Windows 另需系統可用的 WebView2 Runtime。

## 平台與架構

| 平台 | 最低版本 | 支援架構 | 網頁引擎 |
| --- | --- | --- | --- |
| Android | Android 6.0 / API 23 | armeabi-v7a、arm64-v8a、x86_64 | 裝置的 Android System WebView |
| Windows | Windows 11 / Build 22000 | x64、ARM64 | Microsoft Edge WebView2 Evergreen |

Android 應用沒有自行編譯的 JNI / .so，通用 APK 可在上述三種架構使用，不必下載三個 APK。網頁引擎由系統提供，架構對應的 WebView 必須可用；Android 6 的 WebView 更新與網站相容性受裝置限制，降低 minSdk 不代表能在舊系統使用最新 Chromium。

Windows 11 不提供 ARMv7 系統，因此 Windows 發佈 x64 和 ARM64。Windows 版本使用 .NET 10 WPF，發佈包內含 .NET Runtime；WebView2 Runtime 由系統另行提供，缺少時會顯示提示，不會自行安裝。下載入口：[Microsoft WebView2](https://developer.microsoft.com/microsoft-edge/webview2/)。

## 功能與流暢度調整

- 共用離線首頁，不載入遠端字型或前端框架；首頁背景固定為國民黨藍（#000094）。
- 保留最重要的青天白日標誌持續旋轉：16 秒一圈，以單一 128px 圖像的 CSS transform 實作，避免全螢幕動畫重繪；保留輕量卡片，移除背景模糊與重複陰影。隱藏首頁時暫停動畫。
- Android 使用原生 AppCompat MD1 主題、56dp 工具列、48dp 導航觸控區與漣漪；Windows 使用對應配色、卡片與按鈕回饋。
- 前進、後退、首頁、重新載入、網址／關鍵字辨識、載入進度與失敗提示。
- Android 保留 WebView 預設快取、啟用硬體加速，背景暫停計時器，旋轉／Activity 重建時保存瀏覽狀態，結束時釋放 WebView。
- Windows 最小化時嘗試暫停網頁，還原時恢復；關閉時釋放 WebView2，網頁程序停止後可按重新載入復原。
- 官網站內搜尋仍使用原有的 `https://www.kmt.org.tw/search?q=`，可用性取決於外部網站。

這些調整降低動畫繪製與背景工作的負擔，尚未提供同機前後 FPS、CPU 或耗電量實測。整體網站速度仍取決於裝置、系統網頁引擎、網路及網站本身。

## 編譯與測試

### Android

環境：JDK 17、Gradle 8.7、Android SDK 34 / Build Tools 34.0.0。AGP 8.3.2、Java 17、minSdk 23、targetSdk / compileSdk 34。

```sh
gradle testDebugUnitTest lintDebug assembleDebug
# 連接 Android 6+ 裝置或啟動模擬器後：
gradle connectedDebugAndroidTest
```

APK：`app/build/outputs/apk/debug/app-debug.apk`。這是開發測試簽章；正式發佈請另行配置自己的 release 簽章。倉庫未包含 Gradle Wrapper，需安裝 Gradle 8.7，或使用 Actions 已固定版本的環境。

### Windows 11

環境：.NET 10 SDK。用 PowerShell 執行：

```powershell
dotnet run --project windows/KmtBrowser.Tests -c Release
dotnet publish windows/KmtBrowser -c Release -r win-x64 --self-contained true -o windows/publish/win-x64
dotnet publish windows/KmtBrowser -c Release -r win-arm64 --self-contained true -o windows/publish/win-arm64
```

完整複製對應的發佈資料夾，再執行 `KmtBrowser.exe`；不要只取出 exe。瀏覽資料保存在 `%LOCALAPPDATA%/KmtBrowser/WebView2`。快捷鍵：Ctrl+L 網址列、Ctrl+R / F5 重載、Alt+Left / Right 前後頁、Alt+Home 首頁、Esc 停止載入。

### GitHub Actions

`Build and test browser` 工作流包含：

- Android JVM 導航測試、Lint、通用 Debug APK。
- API 23 / 34 x86_64 模擬器測試：離線首頁、背景色、旋轉動畫樣式與資源載入、Activity 重建。
- Windows 導航測試與 x64、ARM64 自包含發佈包。

在 Actions 對應建置的 Artifacts 下載 `KMT-Android-universal`、`KMT-Windows11-win-x64` 或 `KMT-Windows11-win-arm64`。模擬器測試不能替代 ARMv7 / ARM64 真機測試；跨架構編譯成功也不能替代 Windows ARM64 真機測試。

推送 main 後，全部建置與測試成功才會自動發佈對應 VERSION 的 Release，附上同次建置的 APK、兩個 Windows 壓縮包與 SHA256SUMS.txt。既有版本的程式變更必須遞增版本，不覆蓋歷史標籤。

## 後續修改流程

每次修改完成，都必須更新本 README 與相應 Release 說明。程式或安裝包變更時同步遞增 VERSION、Android 與 Windows 版本號，新增 `docs/releases/v<版本>.md`，完成檢查並確認附件可下載。具體規則記錄於 [AGENTS.md](AGENTS.md)。

## 目錄與客製化

- `app/src/main/assets/`：兩個平台共用的首頁、旗幟、旋轉白日標誌與肖像。
- `app/src/main/res/`：Android MD1 主題、原生佈局、圖示。
- `app/src/main/java/com/chromium/kmt/browser/`：Android WebView 控制與導航解析。
- `windows/KmtBrowser/`：WPF 介面、WebView2 與導航控制。
- `.github/workflows/build.yml`：建置、測試與下載產物。

修改搜尋服務時，同步調整 `home.html` 的表單與 CSP、Android `Navigation.java` 以及 Windows `Navigation.cs`。目前仍為單頁瀏覽器，沒有分頁、書籤、帳號同步或完整下載管理。
