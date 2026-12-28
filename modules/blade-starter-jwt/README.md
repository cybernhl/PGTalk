# blade-starter-jwt

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-starter-jwt`（org.springblade:blade-starter-jwt:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

JWT 權杖、Spring Boot starter 封裝

- Java 檔：6 個
- 主要 package：`org.springblade.core.jwt`、`org.springblade.core.jwt.config`、`org.springblade.core.jwt.constant`、`org.springblade.core.jwt.props`、`org.springblade.core.jwt.serializer`
- 內部依賴：`blade-core-auto`

原碼在 `source/pgtalk-tool-service/blade-starter-jwt/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

## Java 硬編碼 secret 已遮蔽（placeholder）

- `src/main/java/org/springblade/core/jwt/constant/JwtConstant.java`

高信心 secret 字面值已換成 placeholder 以便編譯；原值只在交付壓縮檔，run 階段需以本機設定補回。


## 2026-12-28 更新：排除檔已放回

Sit 明確授權全部放入公開 repo（前公司約 2024 已倒閉、銀行 jar 為 2023 舊版過時效）。先前排除的設定檔已照原路徑放回 dummy 版（鍵名完整、值 placeholder），真值走 GitHub Actions secrets，見 docs/actions-secrets.md。Actions 試跑仍以 command-line dummy overlay 蓋過外部服務位址，不連真實外部服務。
