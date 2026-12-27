# blade-starter-ribbon

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-ribbon`（org.springblade:blade-starter-ribbon:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

Ribbon 負載平衡、Spring Boot starter 封裝

- Java 檔：10 個
- 主要 package：`org.springblade.core.ribbon.predicate`、`org.springblade.core.ribbon.rule`、`org.springblade.core.ribbon.support`、`org.springblade.core.ribbon.utils`
- 內部依賴：`blade-core-auto`

原碼在 `source/pgtalk-tool-service/blade-starter-ribbon/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

