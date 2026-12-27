# blade-swagger

Shadow subproject 對應原 Maven module `pgtalk-admin-service/blade-ops/blade-swagger`（org.springblade:blade-swagger:2.9.0.RELEASE）。

## 這一層做什麼（依名稱/package 推斷）

API 文件（Swagger/Knife4j）

- Java 檔：1 個
- 主要 package：`org.springblade.swagger`
- 內部依賴：`blade-common`、`blade-core-cloud`、`blade-starter-metrics`

原碼在 `source/pgtalk-admin-service/blade-ops/blade-swagger/`（唯讀），本目錄只有 Gradle 投影設定，sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` 照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。


## Run（2026-12-28 驗證）

- 啟動：`gradle :modules:blade-swagger:runSwagger`（JavaExec，main
  `org.springblade.swagger.SwaggerApplication`，port 18000，dev profile）。
- 外部服務（真實）：Nacos（config+discovery，`nacos/nacos-server:v2.0.3`
  standalone 對齊 nacos-client 2.0.3）、Redis（傳遞依賴的 reactive redis
  health indicator 需要，表面看不出來，第一次 run 才發現）。
- Mock 標記：Sentinel dashboard 指向 dummy 位址；Boot Admin client 停用；
  Knife4j 聚合 routes 仍指原內網 IP，下游服務不在場，聚合抓取未證明。
  真實環境要換回：sentinel dashboard 位址、boot admin server、
  knife4j.cloud.routes 的下游位址、Nacos 內的 blade.yaml/blade-dev.yaml
  等共享設定（目前 Nacos 空設定，log 有 Ignore empty nacos configuration）。
- Smoke test：`python3 tools/smoke_test.py http://127.0.0.1:18000 --nacos http://127.0.0.1:8848`
  （Actions workflow run-blade-swagger 啟動後自動執行，證據推 ci-run-evidence）。
- 證據：Actions run #3 success，Started in 4.869s，health/info/doc.html/
  swagger-resources 皆 200，Nacos 註冊 healthy。
