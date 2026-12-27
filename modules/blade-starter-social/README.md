# blade-starter-social

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-social`（org.springblade:blade-starter-social:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

第三方社交登入、Spring Boot starter 封裝

- Java 檔：4 個
- 主要 package：`org.springblade.core.social.cache`、`org.springblade.core.social.config`、`org.springblade.core.social.props`、`org.springblade.core.social.utils`
- 內部依賴：`blade-core-auto`、`blade-starter-redis`

原碼在 `source/pgtalk-tool-service/blade-starter-social/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

