# wdcx-im-dispatcher-sys

Shadow subproject 對應原 Maven module `pgtalk-im-service/pgtalk-dispatcher/wdcx-im-dispatcher-sys`（org.springblade:wdcx-im-dispatcher-sys:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

訊息分發、即時通訊

- Java 檔：21 個
- 主要 package：`org.springblade.im.dispatcher`、`org.springblade.im.dispatcher.conf`、`org.springblade.im.dispatcher.consumer`、`org.springblade.im.dispatcher.entity`、`org.springblade.im.dispatcher.factory`、`org.springblade.im.dispatcher.handler`
- Spring Boot 入口：`DispatcherSysApplication`
- 內部依賴：`wdcx-im-dispatcher-starter`

原碼在 `source/pgtalk-im-service/pgtalk-dispatcher/wdcx-im-dispatcher-sys/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

