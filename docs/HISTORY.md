# PGTalk 歷史沿革與思維紀錄

這個檔案記錄專案的歷史沿革，以及每個重要決策背後的思考邏輯：為什麼這樣做、考慮過什麼、否決了什麼、證據是什麼。

規則：

- 每個重要決策或階段變化，追加一筆，寫日期、決策、理由；有 commit 或驗證結果時一併記下。
- 思維邏輯與事實分開寫：Sit 的想法照原意記錄，推測標明是推測。
- 只追加，不改寫舊紀錄；推翻舊決策時新寫一筆，註明取代哪一筆。

---

## 2026-12-25 — 專案成立：舊 server code 復活，先編得過，再跑起來

### 背景（Sit 說明）

- PGTalk 是以前公司倒掉後留下來的 server code，Sit 想把它跑起來。
- 原本用 Maven（POM），dependency 很亂。
- 目標順序：第一步先確認編譯得過；如果可以，最好能實際跑起來；之後再在這個基礎上修改。

### Sit 的遷移思維邏輯

1. **先轉 Gradle，不動原 code。** PGTalk 作 root project，下面照原來的 module 一一對應開 subproject，用 shadow 方式完成各個 subproject：Gradle 的 sourceSets 先指向原來的 source 目錄，dependency 從 POM 翻譯過來，原碼不複製、不修改。
2. **每個 subproject 都編譯通過**，證明 dependency 整理乾淨了，才進下一步。
3. **複製一份到新結構。** 把對應的 source／resource 複製進新的 subproject，改指自己的目錄，再編一次確認；原來那一份在這之前完全不動。
4. **新結構 push 後，原來的 Maven 部分就可以暫時移除**，之後用新結構下去改。
5. **最後試跑**：找 entry point 與 config，把 server 跑起來驗證。

為什麼這樣排（整理自 Sit 的邏輯）：舊 code 的 dependency 是主要風險，先用 shadow 把「編譯系統轉換」和「code 搬家」拆成兩件可分別驗證的事；原 code 全程保留作對照，任何一步失敗都能退回，不會把唯一的一份弄壞。

### 約定

- 編譯驗證走 GitHub Actions，本機不跑 Gradle（Sit 既定規則）。
- 本檔案隨專案走：之後每個決策與階段都記在這裡，不只留在聊天紀錄。
- code 由 Sit 整理完再交付（2026-12-25 時尚未交付）；拿到後第一步先盤點：module 數量與關係、Java 版本、POM 裡是否有私有 repo／system scope jar 等已失聯的 dependency、entry point、外部依賴（DB、config），盤點結果記入本檔案再開始遷移。

### 狀態

- 2026-12-25：repo `cybernhl/PGTalk` 建立連接（deploy key 認證通過），本檔案為第一筆紀錄；等待 Sit 交付 code。
