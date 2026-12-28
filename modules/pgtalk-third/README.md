# pgtalk-third

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-third`（org.springblade:pgtalk-third:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

（無法由名稱推斷，見 package 清單）

- Java 檔：168 個
- 主要 package：`org.springblade.third`、`org.springblade.third.cache`、`org.springblade.third.common.sign`、`org.springblade.third.config`、`org.springblade.third.config.authentication`、`org.springblade.third.config.cqhaircut`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-dict-api`、`blade-resource-api`、`blade-starter-http`、`blade-starter-metrics`、`blade-starter-redis`、`blade-starter-swagger`、`blade-starter-transaction`、`blade-system-api`、`pgtalk-common-starter`、`pgtalk-common-tool`、`pgtalk-creditcard-starter`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-finance-api`、`wdcx-im-group-api`、`wdcx-im-live-api`、`wdcx-im-mq`、`wdcx-im-tool`、`wdcx-im-user-api`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-third/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## 因疑似含 secret 未進公開 repo 的檔案

- `src/main/resources/application-dev.yml`
- `src/main/resources/application-prod.yml`
- `src/main/resources/application-sim.yml`
- `src/main/resources/application-test.yml`

（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）

## Java 硬編碼 secret 已遮蔽（placeholder）

- `src/test/java/LaLaMoveTest.java`
- `src/test/java/TaxiTest.java`
- `src/test/java/ThirdApiTest.java`
- `src/test/java/ThirdTestDemo.java`

高信心 secret 字面值已換成 placeholder 以便編譯；原值只在交付壓縮檔，run 階段需以本機設定補回。


## 2026-12-28 更新：排除檔已放回

Sit 明確授權全部放入公開 repo（前公司約 2024 已倒閉、銀行 jar 為 2023 舊版過時效）。先前排除的設定檔已照原路徑放回 dummy 版（鍵名完整、值 placeholder），真值走 GitHub Actions secrets，見 docs/actions-secrets.md。Actions 試跑仍以 command-line dummy overlay 蓋過外部服務位址，不連真實外部服務。
