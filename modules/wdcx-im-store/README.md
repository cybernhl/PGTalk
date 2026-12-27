# wdcx-im-store

Shadow subproject 對應原 Maven module `pgtalk-im-service/wdcx-im-store`（org.springblade:wdcx-im-store:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

訊息儲存、即時通訊

- Java 檔：13 個
- 主要 package：`org.springblade.im.store`、`org.springblade.im.store.conf`、`org.springblade.im.store.document`、`org.springblade.im.store.entity`、`org.springblade.im.store.mapper`、`org.springblade.im.store.mq`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-starter-metrics`、`blade-starter-mongo`、`wdcx-im-cache`、`wdcx-im-mq`、`wdcx-im-tool`

原碼在 `source/pgtalk-im-service/wdcx-im-store/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## 因疑似含 secret 未進公開 repo 的檔案

- `src/main/resources/application-dev.yml`

（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）

