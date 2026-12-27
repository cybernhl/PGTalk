# pgtalk-user

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-user`（org.springblade:pgtalk-user:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

使用者

- Java 檔：117 個
- 主要 package：`org.springblade.user`、`org.springblade.user.cache`、`org.springblade.user.config`、`org.springblade.user.config.authentication`、`org.springblade.user.config.oss`、`org.springblade.user.config.rabbit`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-dict-api`、`blade-resource-api`、`blade-starter-http`、`blade-starter-metrics`、`blade-starter-redis`、`blade-starter-swagger`、`blade-starter-transaction`、`blade-system-api`、`pgtalk-common-starter`、`pgtalk-common-tool`、`pgtalk-mongo-model`、`wdcx-im-activity-api`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-feed-api`、`wdcx-im-mq`、`wdcx-im-push-api`、`wdcx-im-tool`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-user/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## 因疑似含 secret 未進公開 repo 的檔案

- `src/main/resources/application-dev.yml`
- `src/main/resources/application-prod.yml`
- `src/main/resources/application-sim.yml`
- `src/main/resources/application-test.yml`
- `src/main/resources/private.key`
- `src/main/resources/publicKey.pem`

（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）

## Java 硬編碼 secret 已遮蔽（placeholder）

- `src/main/java/org/springblade/user/utils/SignUtil.java`

高信心 secret 字面值已換成 placeholder 以便編譯；原值只在交付壓縮檔，run 階段需以本機設定補回。

