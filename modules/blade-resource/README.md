# blade-resource

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-ops/blade-resource`（org.springblade:blade-resource:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

（無法由名稱推斷，見 package 清單）

- Java 檔：34 個
- 主要 package：`org.springblade.resource`、`org.springblade.resource.builder.oss`、`org.springblade.resource.builder.sms`、`org.springblade.resource.config`、`org.springblade.resource.controller`、`org.springblade.resource.endpoint`
- 內部依賴：`blade-common`、`blade-core-boot`、`blade-dict-api`、`blade-resource-api`、`blade-starter-metrics`、`blade-starter-oss`、`blade-starter-sms`、`blade-starter-swagger`

原碼在 `source/pgtalk-admin-service/blade-ops/blade-resource/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## 因疑似含 secret 未進公開 repo 的檔案

- `src/main/resources/application.yml`

（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）

