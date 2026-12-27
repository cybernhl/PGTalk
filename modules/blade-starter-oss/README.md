# blade-starter-oss

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-oss`（org.springblade:blade-starter-oss:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

物件儲存（OSS/MinIO/Qiniu 等）、Spring Boot starter 封裝

- Java 檔：21 個
- 主要 package：`org.springblade.core.oss`、`org.springblade.core.oss.config`、`org.springblade.core.oss.enums`、`org.springblade.core.oss.model`、`org.springblade.core.oss.props`、`org.springblade.core.oss.rule`
- 內部依賴：`blade-core-auto`、`blade-core-secure`

原碼在 `source/pgtalk-tool-service/blade-starter-oss/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

