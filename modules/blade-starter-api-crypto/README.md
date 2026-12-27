# blade-starter-api-crypto

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-api-crypto`（org.springblade:blade-starter-api-crypto:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

API 加解密、對外 API 介面定義、Spring Boot starter 封裝

- Java 檔：25 個
- 主要 package：`org.springblade.core.api.crypto`
- 內部依賴：`blade-core-auto`、`blade-core-tool`

原碼在 `source/pgtalk-tool-service/blade-starter-api-crypto/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

