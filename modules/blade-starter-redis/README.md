# blade-starter-redis

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-redis`（org.springblade:blade-starter-redis:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

Redis 快取／分散式鎖、Spring Boot starter 封裝

- Java 檔：27 個
- 主要 package：`org.springblade.core.redis.cache`、`org.springblade.core.redis.config`、`org.springblade.core.redis.lock`、`org.springblade.core.redis.ratelimiter`、`org.springblade.core.redis.serializer`
- 內部依賴：`blade-core-auto`、`blade-core-tool`、`blade-starter-jwt`

原碼在 `source/pgtalk-tool-service/blade-starter-redis/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

