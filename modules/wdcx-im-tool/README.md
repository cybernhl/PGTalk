# wdcx-im-tool

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-commom/wdcx-im-tool`（org.springblade:wdcx-im-tool:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

通用工具、即時通訊

- Java 檔：10 個
- 主要 package：`org.springblade.im.common.tool`
- 內部依賴：`blade-core-tool`

原碼在 `source/pgtalk-app-service/pgtalk-commom/wdcx-im-tool/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## Java 原碼疑似硬編碼 secret（低信心，保留待人工確認）

- `src/main/java/org/springblade/im/common/tool/consant/TipConstant.java`

