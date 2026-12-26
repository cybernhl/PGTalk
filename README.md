# PGTalk

舊 server code 復活專案：原本是 Maven 專案，dependency 很亂；計畫先以 Gradle shadow 方式在不動原 code 的前提下讓每個 subproject 編譯通過，再把 source 複製進新結構、移除原 Maven 部分，最後試著把 server 跑起來。

專案歷史沿革與每個決策背後的思考邏輯，記錄在 [docs/HISTORY.md](docs/HISTORY.md)。

狀態：Phase 0 盤點完成（docs/phase0-inventory.md），第一拆 blade-core-auto 影子投影已建立，編譯驗證走 GitHub Actions。分階段拆，一個成功再下一個。
