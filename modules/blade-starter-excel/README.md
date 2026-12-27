# blade-starter-excel

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-excel`（org.springblade:blade-starter-excel:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

Excel 匯入匯出、Spring Boot starter 封裝

- Java 檔：5 個
- 主要 package：`org.springblade.core.excel.listener`、`org.springblade.core.excel.support`、`org.springblade.core.excel.util`
- 內部依賴：`blade-core-launch`

原碼在 `source/pgtalk-tool-service/blade-starter-excel/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

