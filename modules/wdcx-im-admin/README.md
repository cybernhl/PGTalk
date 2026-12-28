# wdcx-im-admin

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/wdcx-im-admin`（org.springblade:wdcx-im-admin:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

即時通訊、管理後台

- Java 檔：736 個
- 主要 package：`org.springblade.im`、`org.springblade.im.common`、`org.springblade.im.common.agora`、`org.springblade.im.config`、`org.springblade.im.controller`、`org.springblade.im.feign`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-dict-api`、`blade-resource-api`、`blade-starter-datascope`、`blade-starter-http`、`blade-starter-oss`、`blade-starter-swagger`、`blade-starter-trace`、`blade-starter-transaction`、`blade-system-api`、`pgtalk-creditcard-starter`、`pgtalk-mongo-model`、`wdcx-im-creaitcard-api`、`wdcx-im-dao`、`wdcx-im-finance-api`、`wdcx-im-mq`、`wdcx-im-push-api`、`wdcx-im-tool`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/wdcx-im-admin/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## 因疑似含 secret 未進公開 repo 的檔案

- `src/main/resources/application-dev.yml`
- `src/main/resources/application-prod.yml`
- `src/main/resources/application-sim.yml`
- `src/main/resources/application-test.yml`

（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）


## 2026-12-28 更新：排除檔已放回

Sit 明確授權全部放入公開 repo（前公司約 2024 已倒閉、銀行 jar 為 2023 舊版過時效）。先前排除的設定檔已照原路徑放回 dummy 版（鍵名完整、值 placeholder），真值走 GitHub Actions secrets，見 docs/actions-secrets.md。Actions 試跑仍以 command-line dummy overlay 蓋過外部服務位址，不連真實外部服務。
