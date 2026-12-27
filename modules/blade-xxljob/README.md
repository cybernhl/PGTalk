# blade-xxljob

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-ops/blade-xxljob`（org.springblade:blade-xxljob:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

排程任務（XXL-Job）

- Java 檔：7 個
- 主要 package：`org.springblade.job.executor`、`org.springblade.job.executor.cache`、`org.springblade.job.executor.config`、`org.springblade.job.executor.controller`、`org.springblade.job.executor.jobhandler`
- 內部依賴：`blade-common`、`blade-core-cloud`、`blade-core-db`、`blade-core-launch`、`blade-resource-api`、`blade-starter-metrics`、`blade-starter-redis`、`blade-system-api`、`wdcx-im-activity-api`、`wdcx-im-coupon-api`、`wdcx-im-finance-api`、`wdcx-im-live-api`、`wdcx-im-operation-api`、`wdcx-im-third-api`、`wdcx-im-user-api`

原碼在 `source/pgtalk-admin-service/blade-ops/blade-xxljob/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

