# blade-starter-cache

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-cache`（org.springblade:blade-starter-cache:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

快取、Spring Boot starter 封裝

- Java 檔：3 個
- 主要 package：`org.springblade.core.cache.config`、`org.springblade.core.cache.constant`、`org.springblade.core.cache.utils`
- 內部依賴：`blade-core-auto`、`blade-core-tool`、`blade-starter-auth`

原碼在 `source/pgtalk-tool-service/blade-starter-cache/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

