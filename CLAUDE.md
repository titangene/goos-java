# goos-java

用 TDD 重刻 GOOS 書中的 Auction Sniper 範例。專案介紹與使用方式見 [README.md](README.md)。

## 執行 Java

Java 的編譯、執行、測試一律透過腳本在 `toolbox` container 內執行，不在 host 直接跑 `javac`/`java`：

- 全部測試：`scripts/test.sh`
- 單元測試：`scripts/test.sh unit`
- E2E 測試：`scripts/test.sh e2e`
- E2E 測試並在螢幕上顯示 Swing UI（除錯用）：`scripts/test.sh e2e --headed`
- Swing app：`scripts/run-app.sh <itemId> [username] [password]`

## Openfire（XMPP）

E2E 測試和 app 都連到 Openfire，`XMPP_HOSTNAME` 寫死 `"localhost"`：

- 不用先準備環境，第一次跑腳本時會自動跑 setup wizard 建立測試帳號
- 環境管理見 [README.md](README.md#3-管理環境)

## 依賴套件

依賴的 jar 直接 commit 進 `lib/`，不用 Maven/Gradle：

- runtime 需要的放 `lib/deploy`
- 只有開發、測試用的放 `lib/develop`

## Commit message

一律只用英文，格式遵循 Conventional Commits：

```
test(<scope>): red - <紅燈描述> [<書中出處>]
feat(<scope>): green-step - <綠燈途中描述> [<書中出處>]
feat(<scope>): green - <綠燈描述> [<書中出處>]
refactor(<scope>): <重構描述> [<書中出處>]
```

- 綠燈途中（`green-step`）：紅燈要多個步驟才能轉綠時，把綠燈拆成多個 commit，每個 `green-step` 只讓失敗點往後推進，測項在這些 commit 仍然是紅的
  - 最後一個 commit 用 `green`，測項在這個 commit 才全部轉綠
  - 每個 `green-step` 的失敗也必須是「跑測試後的失敗」，不可以是編譯錯誤或環境錯誤

- `<scope>`：測試層級（`unit`/`integration`/`e2e`）或模組名（`ui`/`api`/`redis`...），選辨識度高的；跨很多模組時省略
- `<紅燈描述>`/`<綠燈描述>`：精簡描述重點，不寫完整測試方法名稱
- `<書中出處>`：這個 commit 涵蓋到書中的位置，可組合章節、小節、頁碼，例如 `[3.6]`、`[p42]`、`[ch10 p85]`、`[3.6 p42]`
- `test`/`feat` 的 body 一定要加 `Test case: <完整測試方法名稱>`
- `green-step` 的 body 在 `Test case:` 下一行再加 `Still red at: <接下來失敗的斷言>`
- 一個 commit 涉及不同測試層級的 test case 時，不可混在同一行 `Test case:`，改成依層級分行，並標示各自的狀態：
  - 標題的 `<scope>` 和 `green`/`green-step` 以這個 commit 轉綠的測試層級為準
  - 新增且已綠燈：`Unit test cases (new, green): <完整測試方法名稱>`
  - 還在綠燈途中：`E2E test case (green-step, still red): <完整測試方法名稱>`，下一行加 `E2E still red at: <接下來失敗的斷言>`
- 使用者貼了書中內文當補充說明時，body 要再加一行精簡摘要，不可照抄原文

範例：

```
test(e2e): red - missing "Lost" status on close [11.2.1 p96]

Test case: sniperJoinsAuctionUntilAuctionCloses
```

```
feat(e2e): green-step - join the auction chat from Main [11.2.4 p100]

Test case: sniperJoinsAuctionUntilAuctionCloses
Still red at: the sniper does not show Lost after the auction closes
```

```
feat(unit): green - show bidding sniper details in the table row [15.2.3 p159]

Unit test cases (new, green): hasEnoughColumns, setsSniperValuesInColumns
E2E test case (green-step, still red): sniperWinsAnAuctionByBiddingHigher
E2E still red at: the last price column still shows 1000 after the sniper starts winning
```

```
refactor(ui): extract AuctionEventListener [p42]
```
