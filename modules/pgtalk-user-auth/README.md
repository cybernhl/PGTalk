# pgtalk-user-auth

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-user-auth`（org.springblade:pgtalk-user-auth:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

認證／授權、使用者

- Java 檔：7 個
- 主要 package：`org.springblade.user`、`org.springblade.user.config.authentication`、`org.springblade.user.config.rest`、`org.springblade.user.controller`、`org.springblade.user.model`、`org.springblade.user.utils`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-starter-http`、`blade-starter-metrics`、`blade-starter-redis`、`blade-starter-swagger`、`blade-system-api`、`pgtalk-common-tool`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-tool`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-user-auth/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## 因疑似含 secret 未進公開 repo 的檔案

- `src/main/resources/private.key`
- `src/main/resources/publicKey.pem`

（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）

