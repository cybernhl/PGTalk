# blade-core-launch

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-core-launch`（org.springblade:blade-core-launch:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

啟動器（環境、Nacos 配置載入）、核心基礎

- Java 檔：19 個
- 主要 package：`org.springblade.core.launch`、`org.springblade.core.launch.config`、`org.springblade.core.launch.constant`、`org.springblade.core.launch.log`、`org.springblade.core.launch.props`、`org.springblade.core.launch.server`
- 內部依賴：`blade-core-auto`

原碼在 `source/pgtalk-tool-service/blade-core-launch/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。

