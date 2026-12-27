# blade-gateway-admin

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-gateway`（org.springblade:blade-gateway:2.9.0.RELEASE）。

注意：`blade-gateway` 在 admin 與 app 各有一份，此目錄是 pgtalk-admin-service 那份，故命名為 `blade-gateway-admin` 區分。

## 這一層做什麼（依名稱/package 推斷）

API 網關（路由、限流、鑑權轉發）、管理後台

- Java 檔：17 個
- 主要 package：`org.springblade.gateway`、`org.springblade.gateway.config`、`org.springblade.gateway.dynamic`、`org.springblade.gateway.filter`、`org.springblade.gateway.handler`、`org.springblade.gateway.props`
- 內部依賴：`blade-common`、`blade-core-launch`、`blade-starter-jwt`、`blade-starter-metrics`

原碼在 `source/pgtalk-admin-service/blade-gateway/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

