# blade-core-boot

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-core-boot`（org.springblade:blade-core-boot:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

Boot 基礎封裝、核心基礎

- Java 檔：22 個
- 主要 package：`org.springblade.core.boot.config`、`org.springblade.core.boot.ctrl`、`org.springblade.core.boot.error`、`org.springblade.core.boot.file`、`org.springblade.core.boot.props`、`org.springblade.core.boot.request`
- 內部依賴：`blade-core-auto`、`blade-core-cloud`、`blade-core-context`、`blade-core-db`、`blade-core-secure`、`blade-starter-cache`、`blade-starter-log`、`blade-starter-mybatis`、`blade-starter-redis`

原碼在 `source/pgtalk-tool-service/blade-core-boot/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

