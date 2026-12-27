# blade-core-tool

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-core-tool`（org.springblade:blade-core-tool:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

通用工具、核心基礎

- Java 檔：103 個
- 主要 package：`org.springblade.core.tool.api`、`org.springblade.core.tool.beans`、`org.springblade.core.tool.config`、`org.springblade.core.tool.constant`、`org.springblade.core.tool.convert`、`org.springblade.core.tool.function`
- 內部依賴：`blade-core-auto`、`blade-core-launch`

原碼在 `source/pgtalk-tool-service/blade-core-tool/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## Java 原碼疑似硬編碼 secret（低信心，保留待人工確認）

- `src/main/java/org/springblade/core/tool/utils/RegexUtil.java`

