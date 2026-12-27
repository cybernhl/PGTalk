# pgtalk-group

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-group`（org.springblade:pgtalk-group:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

群組

- Java 檔：38 個
- 主要 package：`org.springblade.group`、`org.springblade.group.cache`、`org.springblade.group.config`、`org.springblade.group.controller`、`org.springblade.group.feign`、`org.springblade.group.model.constants`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-resource-api`、`blade-starter-metrics`、`blade-starter-redis`、`blade-starter-swagger`、`blade-starter-transaction`、`blade-system-api`、`pgtalk-common-starter`、`pgtalk-common-tool`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-finance-api`、`wdcx-im-mq`、`wdcx-im-tool`、`wdcx-im-user-api`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-group/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## 因疑似含 secret 未進公開 repo 的檔案

- `src/test/resources/application-dev.yml`

（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）

