# PGTalk

舊 server code 復活專案：原本是 Maven 專案，dependency 很亂；計畫先以 Gradle shadow 方式在不動原 code 的前提下讓每個 subproject 編譯通過，再把 source 複製進新結構、移除原 Maven 部分，最後試著把 server 跑起來。

專案歷史沿革與每個決策背後的思考邏輯，記錄在 [docs/HISTORY.md](docs/HISTORY.md)。

狀態（2026-12-28）：全跑完成。105/105 jar module 編譯全綠（原 5 blocked
以 bank-sdk-mock-stub 簽名 stub 解，見 modules/bank-sdk-mock-stub/README.md，
真實銀行 SDK 仍需私有 jar）；35/35 入口 run-verified（mock-first +
Python smoke，矩陣見 docs/run-matrix.md）；source 已抽入 modules/<name>/src
真實 subproject，source/ 投影樹已移除。DB 批次用 MariaDB4j 嵌入式
MariaDB 11.4.5（db/schema-bladex.sql DDL）。未證明：業務正確性、真實
第三方整合、seed 資料、真實設定/secret（37 檔排除清單在各 module README）。