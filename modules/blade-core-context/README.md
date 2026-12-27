# blade-core-context

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-core-context`（org.springblade:blade-core-context:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

上下文（租戶/使用者上下文傳遞）、核心基礎

- Java 檔：10 個
- 主要 package：`org.springblade.core.context`、`org.springblade.core.context.config`、`org.springblade.core.context.listener`、`org.springblade.core.context.props`
- 內部依賴：`blade-core-auto`、`blade-core-tool`

原碼在 `source/pgtalk-tool-service/blade-core-context/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

