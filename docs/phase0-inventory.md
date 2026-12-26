# Phase 0 盤點（2026-12-27）

來源：Sit 交付的壓縮檔（PGTalk_Shadow，102 MB），原始專案 `pgtalk-030117`。
盤點方法：解析全部 pom.xml（不執行任何原始 script／build），含 parent 繼承的有效 dependency。

## 規模

- Maven module 共 **122** 個（jar 105、pom 17），Java 檔 4,170 個（module 內）。
- 四個 service：pgtalk-admin-service 31、pgtalk-app-service 42、pgtalk-im-service 12、pgtalk-tool-service 37。
- dependency 引用共 700 筆；外部 artifact 140 種；448 筆無版本、靠 dependencyManagement／BOM 管理。
- 重複 artifactId 只有一個：`blade-gateway`（admin 與 app 各一份，投影時要分開命名）。
- `org.springblade` 的 dependency 全部能在樹內找到對應 module，沒有指向樹外的 BladeX artifact——
  也就是說 blade-core-*／blade-starter-* 的源碼都在 pgtalk-tool-service 裡，不必去私有 Nexus 撈 jar。

## 版本鎖定（原 POM／BOM，未更動）

- Java 1.8、Spring Boot 2.3.12.RELEASE、Spring Cloud Hoxton.SR12（im-service 是 SR11）、
  Spring Platform Cairo-SR8、BladeX 2.9.0.RELEASE、Flowable 6.4.2、Dubbo 2.7.8（app）。
- 版本管理：四個 root 都 import blade-bom（在 tool-service 樹內）＋
  spring-boot-dependencies ＋ spring-cloud-dependencies ＋ platform-bom。
  Gradle 側對應作法：`platform(...)` 引入同一批 BOM，不提前做 version catalog。

## Repository 來源

- 私有 Nexus（公司內部 IP，位址不寫入公開 repo）出現在 5 個 pom 的 repositories；
  另有 nexus.bladex.vip 與阿里雲鏡像。
- 外部 dependency 多數是 Maven Central 常見件（Spring、MyBatis-Plus、Alibaba 系、Flowable 等）；
  需逐一驗證的少數：`com.ctbc.bank` 2 件（銀行私有件，中央倉庫大概率沒有）、
  `io.github.lyh200:dynamic-tp-*`、`com.github.xiaoymin:knife4j-*` 等。
  分類結果記在 dependency_provenance（本機完整版），公開版只留彙總。

## 入口點

9 個 SpringBootApplication：im-service 佔 6 個（connection／push／dispatcher×4），
admin 2 個（flow-design、xxljob-admin），tool 1 個（SeataCloudApplication，疑似範例）。
app／admin 的業務服務入口不在這批掃描結果內，之後逐 module 拆時再確認。

## 安全注意（公開 repo）

- 設定檔掃描：56 個 yml／yaml／properties 檔疑似含明文密碼／secret（共 126 處，值未記錄）。
  **原始 source 整包推上公開 repo 前，必須先逐檔清理或排除設定檔。**
  目前作法：只把正在拆的那個 module 的 source 放進 `source/`，逐 module 掃過才進。
- 各 service 帶著自己的 .git 目錄（歷史含什麼未知），不進 repo。

## 拆解順序（bottom-up，一次一個）

有效 dependency（parent 繼承後）零內部依賴的 jar module 只有 3 個：

1. `pgtalk-tool-service/blade-core-auto`（15 個 Java，annotation processor，外部依賴全中央倉庫）← 第一拆
2. `pgtalk-app-service/pgtalk-commom/wdcx-im-mq`（15 個 Java，protostuff＋amqp）
3. `pgtalk-tool-service/blade-starter-ehcache`（1 個 Java）

之後依拓撲往上：blade-core-launch → blade-core-tool → 各 starter → service-api → 業務 module。
完整拓撲在 topology_map.json（公開版已遮蔽私有 repository 位址）。
