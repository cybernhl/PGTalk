# blade-biz-common

Shadow subproject 對應原 Maven module `pgtalk-app-service/blade-biz-common`（org.springblade:blade-biz-common:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

公共程式碼、業務

- Java 檔：23 個
- 主要 package：`org.springblade.common.cache`、`org.springblade.common.config`、`org.springblade.common.constant`、`org.springblade.common.enums`、`org.springblade.common.json`、`org.springblade.common.launch`
- 內部依賴：`blade-core-auto`、`blade-core-launch`、`blade-starter-ribbon`

原碼在 `source/pgtalk-app-service/blade-biz-common/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## Java 原碼疑似硬編碼 secret（低信心，保留待人工確認）

- `src/main/java/org/springblade/common/constant/CommonConstant.java`
- `src/main/java/org/springblade/common/constant/ParamConstant.java`

