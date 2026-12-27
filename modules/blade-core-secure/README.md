# blade-core-secure

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-core-secure`（org.springblade:blade-core-secure:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

安全（XSS/SQL 注入防護等）、核心基礎

- Java 檔：30 個
- 主要 package：`org.springblade.core.secure.annotation`、`org.springblade.core.secure.aspect`、`org.springblade.core.secure.auth`、`org.springblade.core.secure.config`、`org.springblade.core.secure.constant`、`org.springblade.core.secure.handler`
- 內部依賴：`blade-core-auto`、`blade-starter-auth`、`blade-starter-cache`

原碼在 `source/pgtalk-tool-service/blade-core-secure/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

