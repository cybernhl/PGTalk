# blade-core-log4j2

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-core-log4j2`（org.springblade:blade-core-log4j2:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

日誌、Log4j2 日誌、核心基礎

- Java 檔：2 個
- 主要 package：`org.springblade.core.log4j2`
- 內部依賴：`blade-core-auto`、`blade-core-launch`

原碼在 `source/pgtalk-tool-service/blade-core-log4j2/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

