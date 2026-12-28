# PGTalk 歷史沿革與思維紀錄

這個檔案記錄專案的歷史沿革，以及每個重要決策背後的思考邏輯：為什麼這樣做、考慮過什麼、否決了什麼、證據是什麼。

規則：

- 每個重要決策或階段變化，追加一筆，寫日期、決策、理由；有 commit 或驗證結果時一併記下。
- 思維邏輯與事實分開寫：Sit 的想法照原意記錄，推測標明是推測。
- 只追加，不改寫舊紀錄；推翻舊決策時新寫一筆，註明取代哪一筆。

---

## 2026-12-25 — 專案成立：舊 server code 復活，先編得過，再跑起來

### 背景（Sit 說明）

- PGTalk 是以前公司倒掉後留下來的 server code，Sit 想把它跑起來。
- 原本用 Maven（POM），dependency 很亂。
- 目標順序：第一步先確認編譯得過；如果可以，最好能實際跑起來；之後再在這個基礎上修改。

### Sit 的遷移思維邏輯

1. **先轉 Gradle，不動原 code。** PGTalk 作 root project，下面照原來的 module 一一對應開 subproject，用 shadow 方式完成各個 subproject：Gradle 的 sourceSets 先指向原來的 source 目錄，dependency 從 POM 翻譯過來，原碼不複製、不修改。
2. **每個 subproject 都編譯通過**，證明 dependency 整理乾淨了，才進下一步。
3. **複製一份到新結構。** 把對應的 source／resource 複製進新的 subproject，改指自己的目錄，再編一次確認；原來那一份在這之前完全不動。
4. **新結構 push 後，原來的 Maven 部分就可以暫時移除**，之後用新結構下去改。
5. **最後試跑**：找 entry point 與 config，把 server 跑起來驗證。

為什麼這樣排（整理自 Sit 的邏輯）：舊 code 的 dependency 是主要風險，先用 shadow 把「編譯系統轉換」和「code 搬家」拆成兩件可分別驗證的事；原 code 全程保留作對照，任何一步失敗都能退回，不會把唯一的一份弄壞。

### 約定

- 編譯驗證走 GitHub Actions，本機不跑 Gradle（Sit 既定規則）。
- 本檔案隨專案走：之後每個決策與階段都記在這裡，不只留在聊天紀錄。
- code 由 Sit 整理完再交付（2026-12-25 時尚未交付）；拿到後第一步先盤點：module 數量與關係、Java 版本、POM 裡是否有私有 repo／system scope jar 等已失聯的 dependency、entry point、外部依賴（DB、config），盤點結果記入本檔案再開始遷移。

### 狀態

- 2026-12-25：repo `cybernhl/PGTalk` 建立連接（deploy key 認證通過），本檔案為第一筆紀錄；等待 Sit 交付 code。

## 2026-12-27 — code 交付，Phase 0 盤點完成，第一拆 blade-core-auto

### 發生什麼

- Sit 交付壓縮檔（PGTalk_Shadow，102 MB）：原始專案 pgtalk-030117 四個 service
  （admin／app／im／tool），附之前與其他 AI 討論、評估、嘗試的 docs；
  Sit 說做了好幾遍都沒有成功，配置以壓縮檔內那套為準、可以再調整。
- 主 branch 定名 master（不叫 main）；先前誤推的 README＋HISTORY commit 併入 master，
  之後以 rebase 方式處理 history（Sit 更正：rebase，不是 replace）。
- repo 暫時維持 public，Gradle 編譯驗證走 GitHub Actions（本機 Gradle 有問題）；
  分階段拆：一個拆成功再拆下一個。

### 盤點結論（詳見 docs/phase0-inventory.md）

- 122 個 Maven module、4,170 個 Java 檔；Java 1.8、Spring Boot 2.3.12、BladeX 2.9.0。
- org.springblade 依賴全部能在樹內找到源碼，不必依賴已失聯的私有 Nexus 撈 jar。
- 之前嘗試沒落地的原因之一：shadow 根目錄的 build.gradle／settings 是 Android/KMP
  模板殘留，一個 module 都沒 include；文件完整、投影未執行。
- 安全：56 個設定檔疑似含明文 secret，原始 source 不整包上公開 repo；
  只逐 module 掃過後把該 module 的 source 放進 source/（唯讀原碼），
  Gradle subproject 在 modules/ 用 sourceSets 投影。

### 第一拆

- 目標：blade-core-auto（零內部依賴、15 個 Java、外部依賴全在 Maven Central）。
- dependency 照 parent BladeX-Tool 繼承的五件翻譯，版本由
  spring-boot-dependencies platform 與 blade-bom 的 lombok 版本鎖定，不幻想新依賴。
- Actions workflow：JDK 8 + Gradle 7.6.4，跑 :modules:blade-core-auto:build。
- 結果：Actions 第一次紅燈，原因是 spring-boot-configuration-processor 不在
  spring-boot-dependencies BOM 管理範圍、版本為空；以原 spring.boot.version
  2.3.12.RELEASE 明確鎖定後轉綠。第一拆完成：1/122 module 編譯驗證通過。
  失敗 log 取得方式：workflow 失敗時把 log 推到 ci-diagnostics branch，
  不必登入 GitHub 看 log（公開 repo 的 log 頁要登入）。

## 2026-12-27 — 第二拆 wdcx-im-mq，Actions 綠（2/122）

- 目標：pgtalk-app-service/pgtalk-commom/wdcx-im-mq（零內部依賴、15 個 Java，
  RabbitMQ consumer/producer 抽象＋protostuff 序列化）。
- dependency 照原 pom：spring-boot-starter-amqp（BOM 管理）、
  protostuff-core/runtime 原為 optional=true，譯為 compileOnly 1.6.0（blade-bom 版本），
  保持不傳遞的語意；lombok 繼承自 BladeX-Biz root。
- Actions 一次綠燈（master d5822f0），無需修版號。

## 2026-12-27 — 第三拆 blade-starter-ehcache 綠（3/122）；Sit 改自主推進

- ehcache starter 一次綠燈（master 5ad84de）。
- Sit 指示：自己排進度，做完一個接下一個、通過就繼續，不用一直問；
  目標先整個編譯起來、甚至 run 起來，之後再抽進真正的 subproject。
  每個 shadow folder 寫 README 說明這一層做什麼。
- 後續改批次流水線：依拓撲層級逐批投影＋Actions 驗證，紅燈原地修，
  里程碑回報，不再逐 module 請示。

## 2026-12-27 — 自主流水線啟動：產生器 + layer 1 綠（7/105 jar）

- Sit 授權自主排進度：做完一個接下一個、不用逐一請示；先全體編譯、再 run、
  最後抽進真實 subproject；每個 shadow folder 寫 README 說明這一層做什麼。
- `tools/generate_shadow.py` 解析全部 pom（parent 繼承、properties、
  dependencyManagement 含樹內 blade-bom + boot/cloud/platform BOM），
  compile→api、provided→compileOnly、optional→compileOnly、內部依賴→project()，
  版本全數由 pom/BOM 解析（無未管理版號），逐一鎖定。
- 拓撲 11 層（layer 0 已綠 3 個）；layer 1：blade-core-launch、blade-starter-jwt
  （JwtConstant 硬編碼 secret 已 placeholder 遮蔽）、metrics、ribbon，Actions 綠。
- 外部依賴 147 件逐一驗證 Maven Central：僅 5 件不存在——com.ctbc.bank 兩件 +
  com.dxc.epos:client（銀行 install-file jar，壓縮檔「部署/信用卡依賴包」內有 jar
  但屬專有，不上公開 repo）→ pgtalk-creditcard-starter 及其真實下游
  pgtalk-creditcard/finance/third 預計 blocked；com.oracle:ojdbc7、com.taobao:taobao-sdk
  在 Central 與原建置用的 aliyun 公共鏡像皆無、且程式碼零 import，
  以記錄式 deviation 排除（不替代版本），run 階段若真用 Oracle 再補 driver。
- workflow 改為 `gradle assemble testClasses`（編譯 main+test 並打包；
  legacy test 多為需外部服務的整合測試，執行留待 run 階段）。
- layer 2（8 個：biz-common/common/core-log4j2/core-test/core-tool/flow-design/excel/prometheus）Actions 綠，15/105 jar。flow-design 有 4 個疑似 secret 設定檔排除。
- layer 3（14 個，含 blade-gateway-admin/app 區分、core-db 排除 ojdbc7 deviation）初紅：test 編譯缺 lombok（Maven provided 在 test classpath 也在），產生器補 testCompileOnly 後綠，29/105 jar。
- layer 4（7 個）Actions 綠，36/105 jar。
- layer 5（10 個）Actions 綠，46/105 jar。
- layer 6（21 個 api module + core-boot/oss）Actions 綠，67/105 jar。
- layer 7（12 個業務服務）Actions 綠，79/105 jar。
- layer 8（6 個 IM 服務，push 排除 6 個含 .p12 憑證的檔案）Actions 綠，85/105 jar。
- layer 9（6 個）Actions 綠，91/105 jar；pgtalk-creditcard-starter 因 ctbc/dxc 專有 jar 標 blocked。
- layer 10（9 個新 module）+ wdcx-im-admin 亦因 starter 類別 blocked，
  共 blocked 5 個：pgtalk-creditcard-starter / pgtalk-creditcard / pgtalk-finance /
  pgtalk-third / wdcx-im-admin（ctbc/dxc 專有 jar；jar 在壓縮檔部署資料夾，
  是否上公開 repo 或改 private 待 Sit 定）。pgtalk-movie 不 import starter 類別，
  以記錄式 deviation 排除該依賴後納入；pgtalk-activity 同理排除 ctbc 宣告。
  pgtalk-feed 有一處未用 oracle stray import，source 副本記錄式移除。
- 結果：100/105 jar module 編譯驗證（assemble + testClasses），5 blocked，
  17 pom module 為 structural（見 docs/structural-modules.md），合計 122 全數交代。
  疑似 secret 檔案共排除 37 個（17 個 module，逐一列在各 README）；
  Java 硬編碼 secret placeholder 遮蔽 5 處（jwt/feed/live/movie/user）。
- CI 觀察：100 module 全建 daemon heap 不足會拖慢，gradle.properties 設 -Xmx4g + parallel。

## 2026-12-28 — run 階段選服務：blade-swagger

- 盤點 35 個 *Application 入口後選 blade-swagger（Knife4j 文件聚合）：
  只有 1 個 Java、內部依賴僅 blade-common/blade-core-cloud/blade-starter-metrics，
  無 DB/Redis/RabbitMQ/Mongo 需求；唯一外部服務是經 blade-core-cloud 帶入的
  Nacos（config+discovery）、Sentinel dashboard、Boot Admin client。
  設定檔（application.yml 等）未被 secret 排除、已在 repo，port 18000。
  對照組：blade-auth 需 MySQL+Redis+OAuth、wdcx-im-store 需 Mongo+Redis+RabbitMQ、
  dispatcher 需 RabbitMQ+Redis、push 需多家推播憑證，皆較重。
- 打包方式：JavaExec task `runSwagger`（main class 與 runtime classpath 照原樣），
  不引入原建置沒有的 Spring Boot Gradle plugin 版本配對。
- 驗證方式：獨立 workflow run-blade-swagger，Nacos 以 service container
  （nacos/nacos-server:v2.0.3 standalone，對齊 nacos-client 2.0.3）提供，
  位址以命令列參數覆寫 LauncherConstant 的內網預設；Sentinel dashboard 指向
  dummy、Boot Admin client 停用。啟動後 curl /actuator/health 與 /doc.html，
  並查 Nacos instance list 證明註冊。
- Mock 標記（Sit 2026-12-28：先 mock 跑起來看狀況）：Nacos 用真實 service
  container；Sentinel dashboard 指向 dummy 位址（mock，真實環境換回 dashboard）；
  Boot Admin client 停用（mock）；Knife4j 聚合 routes 仍指原內網 IP、聚合目標
  不存在（mock 缺口，doc.html 本體可開、聚合清單抓不到下游）。
  本服務無 DB/Redis/MQ，不需 mock bean。
- Python smoke test：tools/smoke_test.py（stdlib、base URL 參數化，
  本機可重跑 `python3 tools/smoke_test.py http://127.0.0.1:18000 --nacos http://127.0.0.1:8848`），
  Actions 啟動後打 health/info/doc.html/swagger-resources/v2/api-docs/root
  並查 Nacos 註冊，結果推 ci-run-evidence branch 存證。
- 第一次 run 結果：context 啟動成功（Undertow port 18000、Nacos register
  finished、Started SwaggerApplication in 5.808s），但 /actuator/health 503——
  傳遞依賴帶入 spring-data-redis（reactive）health indicator，連不上
  localhost:6379。發現：blade-swagger 表面無 Redis 需求，實際 classpath 有。
  修法：workflow 加 redis:6-alpine service container（真實服務，非 mock）。
- 第二次 run（加 smoke、未加 redis）：health 仍 503，smoke 證據同上。
- 第三次 run 成功（run #3, master 0536ea1, Actions success）：
  Undertow started port 18000、Nacos register finished、
  Started SwaggerApplication in 4.869 seconds。
  Python smoke 結果：/actuator/health 200 {"status":"UP"}、
  /actuator/info 200 {"version":"2.9.0.RELEASE","desc":"blade-swagger"}、
  /doc.html 200（Knife4j UI）、/swagger-resources 200（聚合清單，含工作台/群組等模組）、
  /v2/api-docs 404（本服務無自身 controller，預期）、/ 404（預期）、
  Nacos instance list 200 healthy=true。SMOKE OK。
  存證：ci-run-evidence branch（run.log.txt + smoke.log.txt）。
  未證明：聚合下游真實服務的 api-docs（routes 指原內網 IP，下游不在場）；
  其餘 34 個入口未跑。

## 2026-12-28 — run batch1-ops 11/11 綠
gateway x2（reactive）、admin（reactive+dummy user）、develop、flow-design（idm-url mock）、
log、report、resource、turbine、xxljob-admin、xxljob 全 Started+smoke OK。
關鍵修正：原 Maven compiler -parameters 未翻譯，已補 root build（Feign 參數名依賴它）。

## 2026-12-28 — run batch2-im 6/7 綠，MariaDB4j 路線導入
dispatcher x4、connection、store 綠；push 待 dynamic-tp 全域設定重跑。
根源修正：傳遞依賴把 Spring Boot 拉到 2.5.8，root 強制回原 depMgmt 2.3.12。
Sit 指示 MySQL 用 mariadb4j-intellij-plugin CLI 嵌入式 MariaDB 11.4.5：
workflow 以 JDK17 建 CLI、load db/schema-bladex.sql（DDL only）--keep-running 3307，
服務 JDBC mysql driver 連入；batch2 store 已在此 workflow 下綠。與真實 MySQL 差異：
MariaDB 11.4 vs MySQL 5.7/8 語法相容但非同一引擎，seed 資料未匯入。

## 2026-12-28 — A 段完成：35/35 入口 run-verified
batch1-ops 11、batch2-im 7、batch3-admin-biz 5、batch4-app-biz 10、
blade-swagger、wdcx-im-admin（bank mock stub）全 Started+HTTP+Python smoke。
DB 批次用 MariaDB4j CLI 嵌入式 MariaDB 11.4.5（JDK17 建 CLI、load DDL、
mysql driver 連入）；batch1/2 初期用 mysql service container，之後改 MariaDB4j。
編譯 105/105 jar + bank-sdk-mock-stub 全綠（原 5 blocked 以 mock stub 解）。
未證明：業務正確性、真實第三方整合（推播/簡訊/支付 mock）、seed 資料、真實銀行 SDK。

## 2026-12-28 — B 段完成：source 抽入真實 subproject
105 jar module + bank-sdk-mock-stub 的 src 已複製進 modules/<name>/src，
移除自訂 sourceSets 改用 Gradle 預設，source/ 投影樹與 pom 副本移除
（原路徑對照保留在各 module README 與 docs/topology_map.json）。
被排除的 secret 設定檔維持排除、placeholder 保留標記。

## 2026-12-28 — provenance/銀行 jar/seed 放 repo；secret 真值改 Actions secrets

- 授權與理由（Sit 原話大意）：前公司約 2024 已倒閉；銀行 jar 是 2023
  舊版、已過時效。Sit 先說全部都放，隨即改決定：secret 真值不進 repo，
  改用 GitHub Actions secrets（真值從未 commit/push，只在本機 working
  tree 出現過即改回 dummy）。
- docs/dependency_provenance.json 原檔放入（含私有 Nexus 位址，公司已倒閉）。
- 銀行真 jar 三件放入 libs/bank/（ctbc posapi_mac_j_npg/newposapi_j_npg、
  dxc ApiClient），pgtalk-creditcard-starter 與 pgtalk-activity 改用真 jar，
  bank-sdk-mock-stub 移除退場。ojdbc7/taobao-sdk 壓縮檔內無 jar，
  維持記錄式 deviation（零 import）。
- 先前排除的 50 個檔案照原路徑放回各 module，但 secret 值改 dummy
  placeholder（`${PGTALK_...:dummy}`，鍵名完整）；.p12/private.key/
  publicKey.pem 為 placeholder 文字檔，真檔以 base64 Actions secret 注入。
  Java REDACTED placeholder 維持不還原。清單與新增步驟見
  docs/actions-secrets.md；workflow run-services 已接 env/file secrets，
  未設定 fallback dummy。
- seed SQL 放入 db/：seed-bladex-saber-mysql.sql、seed-bladex-sword-mysql.sql
  （DDL+INSERT 初始資料，來源 pgtalk-admin-service/doc/sql/mysql/）、
  seed-bladex-flowable-mysql.sql。run workflow 暫不匯入 seed：現行
  schema-bladex.sql DDL 已證明啟動，seed 匯入與登入證明留待下一步專門驗證，
  避免 seed 資料干擾 35 台 run 矩陣的既有證據。
- Actions 試跑不連真實外部服務：run-services 以 command-line 參數
  （datasource/redis/rabbitmq/mongo/nacos/sentinel dummy 位址）蓋過
  放回的真設定，優先序高於 application*.yml。
