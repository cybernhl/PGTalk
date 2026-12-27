# PGTalk

舊 server code 復活專案：原本是 Maven 專案，dependency 很亂；計畫先以 Gradle shadow 方式在不動原 code 的前提下讓每個 subproject 編譯通過，再把 source 複製進新結構、移除原 Maven 部分，最後試著把 server 跑起來。

專案歷史沿革與每個決策背後的思考邏輯，記錄在 [docs/HISTORY.md](docs/HISTORY.md)。

狀態（2026-12-27）：shadow 編譯階段完成。122 個 Maven module 全數交代——
100/105 jar module 已投影為 Gradle subproject 並在 GitHub Actions（JDK 8 +
Gradle 7.6.4，`gradle assemble testClasses`）編譯全綠；5 個因中國信託/DXC
專有 jar（不在任何公開倉庫）blocked；17 個 pom module 為 structural
（parent/聚合/BOM，見 docs/structural-modules.md）。
每個 module 的說明在 `modules/<name>/README.md`，原碼唯讀在 `source/`，
產生器在 `tools/generate_shadow.py`，進度在 `docs/migration_progress.json`。
下一階段：把 server run 起來（需補回被排除的 secret 設定檔與外部服務），
之後再把 source 抽進真實 subproject。
