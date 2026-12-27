# pgtalk-common-tool

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-common-tool`（org.springblade:pgtalk-common-tool:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

通用工具、公共程式碼

- Java 檔：23 個
- 主要 package：`org.springblade.common.annotation`、`org.springblade.common.config.token`、`org.springblade.common.model`、`org.springblade.common.model.dto`、`org.springblade.common.model.vo`、`org.springblade.common.utils`
- 內部依賴：`blade-biz-common`、`blade-starter-metrics`、`blade-starter-mybatis`、`blade-starter-redis`、`blade-starter-swagger`、`blade-system-api`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-tool`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-common-tool/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

