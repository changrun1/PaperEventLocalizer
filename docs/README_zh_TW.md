# PaperEventLocalizer 繁體中文說明

PaperEventLocalizer 用來解決「EssentialsX Discord 外框已翻成中文，但死亡訊息、進度名稱、踢出原因仍是英文」的問題。

外掛會從 Mojang 官方資產 CDN 下載與伺服器版本相符的繁中語系檔，驗證 SHA-1 後快取在本機，再將 Paper 事件中的可翻譯元件轉成繁中，最後透過 EssentialsX Discord 官方 API 送出。專案與發行 JAR 不會夾帶或重新散布 Mojang 語系檔。

## 支援內容

- 死亡訊息，包含玩家、怪物、物品等巢狀名稱
- 進度名稱，例如「石器時代」而不是只有「完成了一個成績」
- 踢出原因；Minecraft 翻譯鍵會直接翻譯，常見純文字原因可在設定中補別名
- `/pel status`、`/pel reload`、`/pel test` 管理指令

## 需求

- Paper 26.1.2 以上
- Java 25 以上
- EssentialsX Discord 2.21.2 以上
- 第一次啟動時可連線 Mojang；成功後會使用快取

## 安裝

1. 把 `PaperEventLocalizer-<版本>.jar` 放進 `plugins/`。
2. 編輯 `plugins/EssentialsDiscord/config.yml` 的 `message-types`：

   ```yaml
   message-types:
     death: none
     advancement: none
     kick: none

     localized-death: primary
     localized-advancement: primary
     localized-kick: staff
   ```

   原本三個類型設成 `none` 是為了避免英文與中文各出現一次。`primary`、`staff` 可依你的 EssentialsX Discord 頻道鍵調整。
3. 完整重啟伺服器。不要使用 Bukkit `/reload` 安裝外掛。
4. 在主控台執行 `pel status`，應看到 `zh_tw` 與載入筆數。
5. 執行 `pel test`，會向 Discord 送出三則有 `[測試]` 標記的通知。

如果正式設定是由範本、環境變數或 secrets 產生，請修改來源範本，不要只改下次啟動會被覆蓋的暫存檔。

## 設定

預設設定請看 [`config.yml`](../src/main/resources/config.yml)。可調整：

- `locale`：Minecraft 語系代碼，預設 `zh_tw`
- `download-timeout-seconds`：官方資產下載逾時
- `messages`：Discord 通知格式
- `kick-reason-aliases`：只對完全相符的純文字踢出原因套用翻譯

可用變數：

| 訊息 | 變數 |
| --- | --- |
| death | `{deathmessage}` |
| advancement | `{displayname}`、`{advancement}` |
| kick | `{displayname}`、`{reason}` |

## 更新與回復

更新前先備份舊 JAR 與兩個外掛的設定。更新 JAR 後完整重啟，再執行 `pel status`、`pel test`。

若要回復：

1. 停止伺服器並移除 PaperEventLocalizer JAR。
2. 把 EssentialsX Discord 的 `death`、`advancement`、`kick` 路由恢復原值。
3. 刪除或保留 `localized-*` 路由皆可；沒有外掛送訊息時不會產生通知。
4. 啟動伺服器並檢查日誌。

## 已知限制

- 管理員自行輸入的自由文字踢出原因不會自動機翻，可用 `kick-reason-aliases` 補上精確對應。
- 資料包若使用純文字而非 Minecraft 翻譯鍵，會保留作者原文。
- 外掛只替換 Discord 輸出，不會修改遊戲內顯示給玩家的訊息。

## 隱私與授權

外掛只向 Mojang 官方 metadata 與 asset 主機發出 GET 請求，不會上傳玩家資料，也不會讀取 Discord token。程式碼採 MIT License；執行時下載的 Minecraft 語系資產不屬於本專案授權範圍。本專案與 Mojang Studios、Microsoft、PaperMC、EssentialsX 無隸屬關係。
