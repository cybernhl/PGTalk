# pgtalk-common-starter

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-common-starter`（org.springblade:pgtalk-common-starter:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

公共程式碼、Spring Boot starter 封裝

- Java 檔：16 個
- 主要 package：`org.springblade.common.aspect`、`org.springblade.common.cache`、`org.springblade.common.config.i18n`、`org.springblade.common.config.json`、`org.springblade.common.config.rabbit`、`org.springblade.common.mq`
- 內部依賴：`blade-biz-common`、`blade-starter-metrics`、`blade-starter-redis`、`blade-starter-trace`、`blade-system-api`、`pgtalk-common-tool`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-mq`、`wdcx-im-tool`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-common-starter/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## 因疑似含 secret 未進公開 repo 的檔案

- `src/main/resources/messages_en_JP.properties`
- `src/main/resources/messages_en_TH.properties`
- `src/main/resources/messages_en_US.properties`
- `src/main/resources/messages_zh_CN.properties`
- `src/main/resources/messages_zh_TW.properties`

（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）

