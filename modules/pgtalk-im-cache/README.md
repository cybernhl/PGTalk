# pgtalk-im-cache

Shadow subproject 對應原 Maven module `pgtalk-im-service/pgtalk-im-common/pgtalk-im-cache`（org.springblade:pgtalk-im-cache:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

快取、即時通訊

- Java 檔：2 個
- 主要 package：`org.springblade.common.im.cache`
- 內部依賴：`blade-starter-redis`

原碼在 `source/pgtalk-im-service/pgtalk-im-common/pgtalk-im-cache/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

