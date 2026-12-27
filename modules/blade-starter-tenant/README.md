# blade-starter-tenant

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-tenant`（org.springblade:blade-starter-tenant:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

多租戶、Spring Boot starter 封裝

- Java 檔：25 個
- 主要 package：`org.springblade.core.tenant`、`org.springblade.core.tenant.annotation`、`org.springblade.core.tenant.aspect`、`org.springblade.core.tenant.config`、`org.springblade.core.tenant.constant`、`org.springblade.core.tenant.dynamic`
- 內部依賴：`blade-core-auto`、`blade-starter-cache`、`blade-starter-mybatis`

原碼在 `source/pgtalk-tool-service/blade-starter-tenant/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

