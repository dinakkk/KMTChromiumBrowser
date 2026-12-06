# 專案工作規則

- 每次完成專案修改，都要同步更新 README 與對應的 GitHub Release：說明功能、相容性、安裝方式、驗證結果和實際限制。
- 青天白日標誌持續旋轉及國民黨藍（#000094）首頁背景是核心需求，不得以效能最佳化為由移除。
- 程式或安裝包有變更時，遞增 VERSION、Android versionName / versionCode、Windows Version 與 manifest 版本，並新增 docs/releases/v<版本>.md。
- 執行適當的建置與測試後，使用相同提交產生的 APK、Windows x64 / ARM64 壓縮包與 SHA256SUMS.txt 發佈 Release。保留歷史版本，不移動已發佈的標籤。
- 純文件修改也要檢查並更新相應 Release 說明；不得把舊標籤的安裝包描述為較新程式碼的建置。
- 確認 Release 已公開、版本與下載附件正確，才可報告發佈完成；若無法完成，明確說明阻礙與尚未完成的步驟。
