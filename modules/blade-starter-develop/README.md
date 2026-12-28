# blade-starter-develop

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-develop`（org.springblade:blade-starter-develop:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

程式碼產生／開發工具、Spring Boot starter 封裝

- Java 檔：3 個
- 主要 package：`org.springblade.develop`、`org.springblade.develop.constant`、`org.springblade.develop.support`
- 內部依賴：`blade-core-tool`

原碼在 `source/pgtalk-tool-service/blade-starter-develop/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## 因疑似含 secret 未進公開 repo 的檔案

- `src/main/resources/templates/code.properties`

（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）


## 2026-12-28 更新：排除檔已放回

Sit 明確授權全部放入公開 repo（前公司約 2024 已倒閉、銀行 jar 為 2023 舊版過時效）。先前排除的設定檔已照原路徑放回 dummy 版（鍵名完整、值 placeholder），真值走 GitHub Actions secrets，見 docs/actions-secrets.md。Actions 試跑仍以 command-line dummy overlay 蓋過外部服務位址，不連真實外部服務。
