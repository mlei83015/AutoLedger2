自動記帳 AutoLedger v0.1 自用 Android 版

這一版先做「主要自動記帳」：
1. 讀取 Android 手機通知
2. 自動判斷 LINE Pay / 銀行 / 付款 / 入帳通知
3. 自動抓金額
4. 自動分類成支出或收入
5. 存在手機本機
6. App 首頁顯示今日支出、昨日支出、收入與近期紀錄
7. 每天早上 9:00 推送昨日記帳報告

重要限制：
- 這裡的執行環境沒有 Android SDK / Gradle，所以我無法直接在這裡編譯成可安裝 APK。
- 這包是完整 Android Studio 專案。你用 Android Studio 開啟後，可以直接 Build APK。
- Android 會要求你手動開啟「通知讀取權限」，不然任何 App 都不能偷看其他 App 通知。
- 付款通知內容如果被銀行 App 隱藏，App 也抓不到完整金額。
- 這一版資料只存在手機本機，沒有上傳到雲端。

怎麼產生 APK：
1. 電腦安裝 Android Studio。
2. 打開 Android Studio。
3. 選 Open，選擇這個 AutoLedger 資料夾。
4. 等它自動 Sync Gradle。
5. 點選上方 Build > Build Bundle(s) / APK(s) > Build APK(s)。
6. 完成後 Android Studio 右下角會出現 locate，點它就能找到 APK。
7. 把 APK 傳到你的 Android 手機安裝。

手機第一次使用：
1. 打開「自動記帳」。
2. 按「① 開啟通知讀取權限」。
3. 找到「自動記帳通知讀取」，打開允許。
4. 回到 App，狀態會變成已開啟。
5. 按「② 開啟本 App 通知權限」，允許通知。
6. 可以先按「測試新增」看紀錄會不會出現。
7. 之後收到 LINE Pay、銀行、提款、入帳等通知時，它會嘗試自動記帳。

目前會判斷的關鍵字：
支出：付款成功、付款、消費、扣款、刷卡、提款、轉出、支出、扣帳、支付、LINE Pay
收入：入帳、轉入、匯入、收到匯款、薪資、存入、退款、退貨

金額格式支援：
NT$65
NTD 65
TWD 65
$65
新臺幣65
台幣65
65元
金額：65
扣款：65
付款：65

下一版可以加：
- Google Sheet 同步
- 編輯/刪除單筆紀錄
- 匯出 CSV
- 預算提醒
- 載具發票比對
- 自訂關鍵字


沒有 Android Studio 的替代方式：GitHub Actions 自動產 APK
1. 把整個 AutoLedger 資料夾上傳到 GitHub 新 repo。
2. 進 repo 的 Actions。
3. 選 Build Android APK。
4. 按 Run workflow。
5. 跑完後到 Artifacts 下載 AutoLedger-debug-apk。
6. 裡面會有 app-debug.apk，可以裝到 Android 手機測試。

注意：debug APK 第一次安裝時手機會提示「未知來源」，需要允許安裝。


=== 0.2.0 更新 ===
新增「＋ 手動新增收入 / 支出」功能。
可以自己輸入：
1. 支出或收入
2. 金額
3. 店家 / 來源
4. 分類
5. 備註

手動新增的資料會和自動通知記帳一起統計到今日支出、昨日支出、收入裡。
