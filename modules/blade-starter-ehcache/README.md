# blade-starter-ehcache

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-ehcache`（org.springblade:blade-starter-ehcache:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

快取、Ehcache 本地快取、Spring Boot starter 封裝

- Java 檔：1 個
- 主要 package：`org.springblade.core.ehcache`
- 內部依賴：無

原碼在 `source/pgtalk-tool-service/blade-starter-ehcache/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

