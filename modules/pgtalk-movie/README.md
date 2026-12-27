# pgtalk-movie

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-movie`（org.springblade:pgtalk-movie:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

（無法由名稱推斷，見 package 清單）

- Java 檔：35 個
- 主要 package：`org.springblade.movie`、`org.springblade.movie.config`、`org.springblade.movie.controller`、`org.springblade.movie.feign`、`org.springblade.movie.interceptor`、`org.springblade.movie.model`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-dict-api`、`blade-starter-http`、`blade-starter-metrics`、`blade-starter-redis`、`blade-starter-swagger`、`blade-starter-transaction`、`blade-system-api`、`pgtalk-common-starter`、`pgtalk-common-tool`、`pgtalk-creditcard-starter`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-finance-api`、`wdcx-im-tool`、`wdcx-im-user-api`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-movie/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## Java 硬編碼 secret 已遮蔽（placeholder）

- `src/main/java/org/springblade/movie/config/MovieConfig.java`

高信心 secret 字面值已換成 placeholder 以便編譯；原值只在交付壓縮檔，run 階段需以本機設定補回。

