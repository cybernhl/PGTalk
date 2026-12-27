# wdcx-im-dispatcher-voice

Shadow subproject 對應原 Maven module `pgtalk-im-service/pgtalk-dispatcher/wdcx-im-dispatcher-voice`（org.springblade:wdcx-im-dispatcher-voice:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

訊息分發、即時通訊、語音

- Java 檔：6 個
- 主要 package：`org.springblade.im.dispatcher`、`org.springblade.im.dispatcher.conf`、`org.springblade.im.dispatcher.consumer`、`org.springblade.im.dispatcher.service`
- Spring Boot 入口：`DispatcherVoiceApplication`
- 內部依賴：`wdcx-im-dispatcher-starter`

原碼在 `source/pgtalk-im-service/pgtalk-dispatcher/wdcx-im-dispatcher-voice/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

