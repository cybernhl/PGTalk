# blade-starter-auth

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-auth`（org.springblade:blade-starter-auth:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

認證／授權、Spring Boot starter 封裝

- Java 檔：5 個
- 主要 package：`org.springblade.core.secure`、`org.springblade.core.secure.exception`、`org.springblade.core.secure.utils`
- 內部依賴：`blade-core-tool`、`blade-starter-jwt`

原碼在 `source/pgtalk-tool-service/blade-starter-auth/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

