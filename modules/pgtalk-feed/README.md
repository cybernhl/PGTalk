# pgtalk-feed

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-feed`（org.springblade:pgtalk-feed:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

（無法由名稱推斷，見 package 清單）

- Java 檔：32 個
- 主要 package：`org.springblade.feed`、`org.springblade.feed.cache`、`org.springblade.feed.config`、`org.springblade.feed.controller`、`org.springblade.feed.feign`、`org.springblade.feed.model.dto`
- 內部依賴：`blade-biz-common`、`blade-core-auto`、`blade-core-boot`、`blade-core-test`、`blade-starter-metrics`、`blade-starter-redis`、`blade-starter-swagger`、`blade-starter-transaction`、`blade-system-api`、`pgtalk-common-starter`、`pgtalk-common-tool`、`pgtalk-mongo-model`、`wdcx-im-activity-api`、`wdcx-im-cache`、`wdcx-im-dao`、`wdcx-im-feed-api`、`wdcx-im-friend-api`、`wdcx-im-mq`、`wdcx-im-tool`、`wdcx-im-user-api`

原碼在 `source/pgtalk-app-service/pgtalk-biz-service/pgtalk-app/pgtalk-feed/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## source/ 副本的記錄式修正（原檔在壓縮檔未動）

- `src/main/java/org/springblade/feed/controller/LifeController.java (unused stray import; ojdbc7 not in any public repo)`

## Java 硬編碼 secret 已遮蔽（placeholder）

- `src/main/java/org/springblade/feed/config/LifeConfig.java`

高信心 secret 字面值已換成 placeholder 以便編譯；原值只在交付壓縮檔，run 階段需以本機設定補回。


## 2026-12-28 更新：排除檔已放回

Sit 明確授權全部放入公開 repo（前公司約 2024 已倒閉、銀行 jar 為 2023 舊版過時效）。先前排除的設定檔已照原路徑放回 dummy 版（鍵名完整、值 placeholder），真值走 GitHub Actions secrets，見 docs/actions-secrets.md。Actions 試跑仍以 command-line dummy overlay 蓋過外部服務位址，不連真實外部服務。
