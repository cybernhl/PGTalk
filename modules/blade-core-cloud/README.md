# blade-core-cloud

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-core-cloud`（org.springblade:blade-core-cloud:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

Spring Cloud 基礎封裝、核心基礎

- Java 檔：30 個
- 主要 package：`org.springblade.core.cloud.annotation`、`org.springblade.core.cloud.client`、`org.springblade.core.cloud.feign`、`org.springblade.core.cloud.http`、`org.springblade.core.cloud.hystrix`、`org.springblade.core.cloud.sentinel`
- 內部依賴：`blade-core-auto`、`blade-core-context`、`blade-starter-auth`

原碼在 `source/pgtalk-tool-service/blade-core-cloud/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

