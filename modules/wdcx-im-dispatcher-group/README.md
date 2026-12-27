# wdcx-im-dispatcher-group

Shadow subproject 對應原 Maven module `pgtalk-im-service/pgtalk-dispatcher/wdcx-im-dispatcher-group`（org.springblade:wdcx-im-dispatcher-group:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

訊息分發、群組、即時通訊

- Java 檔：6 個
- 主要 package：`org.springblade.im.dispatcher`、`org.springblade.im.dispatcher.conf`、`org.springblade.im.dispatcher.consumer`、`org.springblade.im.dispatcher.service`
- Spring Boot 入口：`DispatcherGroupApplication`
- 內部依賴：`wdcx-im-dispatcher-starter`

原碼在 `source/pgtalk-im-service/pgtalk-dispatcher/wdcx-im-dispatcher-group/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

