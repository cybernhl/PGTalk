# blade-core-auto

Shadow subproject 對應原 Maven module `pgtalk-tool-service/blade-core-auto`
（org.springblade:blade-core-auto:2.9.0.RELEASE）。

這一層做什麼：BladeX 的 annotation processor 模組，編譯期產生
AutoService 註冊等輔助程式碼（15 個 Java），是 tool 鏈最底層、零內部依賴，
所以被選為第一拆。原碼在 `source/pgtalk-tool-service/blade-core-auto/`（唯讀），
本目錄只有 Gradle 投影設定，sourceSets 指回原碼。
