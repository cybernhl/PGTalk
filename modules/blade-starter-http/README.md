# blade-starter-http

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-http`（org.springblade:blade-starter-http:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

HTTP 用戶端封裝、Spring Boot starter 封裝

- Java 檔：18 個
- 主要 package：`org.springblade.core.http`、`org.springblade.core.http.util`
- 內部依賴：`blade-core-tool`

原碼在 `source/pgtalk-tool-service/blade-starter-http/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

