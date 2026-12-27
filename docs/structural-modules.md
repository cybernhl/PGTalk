# Structural (pom-packaging) modules

17 個 pom-packaging module 不建 Java subproject：它們是 parent／聚合／BOM，
其 dependency、dependencyManagement 與 properties 已由 `tools/generate_shadow.py`
解析並翻譯進每個 jar module 的 build.gradle.kts（版本鎖定、平台 BOM）。

| 原路徑 | 座標 | 角色 | 子 module 數 |
|---|---|---|---|
| `pgtalk-admin-service` | org.springblade:BladeX | service root parent | 9 |
| `pgtalk-admin-service/blade-ops` | org.springblade:blade-ops | 聚合 parent | 11 |
| `pgtalk-admin-service/blade-ops-api` | org.springblade:blade-ops-api | 聚合 parent | 2 |
| `pgtalk-admin-service/blade-plugin` | org.springblade:blade-plugin | 聚合 parent | 0 |
| `pgtalk-admin-service/blade-plugin-api` | org.springblade:blade-plugin-api | 聚合 parent | 0 |
| `pgtalk-admin-service/blade-service` | org.springblade:blade-service | 聚合 parent | 3 |
| `pgtalk-admin-service/blade-service-api` | org.springblade:blade-service-api | 聚合 parent | 5 |
| `pgtalk-app-service` | org.springblade:BladeX-Biz | service root parent | 5 |
| `pgtalk-app-service/pgtalk-biz-service` | org.springblade:pgtalk-biz-service | 聚合 parent | 3 |
| `pgtalk-app-service/pgtalk-biz-service/pgtalk-app` | org.springblade:pgtalk-app | 聚合 parent | 17 |
| `pgtalk-app-service/pgtalk-commom` | org.springblade:pgtalk-commom | 聚合 parent | 3 |
| `pgtalk-app-service/pgtalk-service-api` | org.springblade:pgtalk-service-api | 聚合 parent | 13 |
| `pgtalk-im-service` | org.springblade:pgtalk-im-service | service root parent | 5 |
| `pgtalk-im-service/pgtalk-dispatcher` | org.springblade:pgtalk-dispatcher | 聚合 parent | 5 |
| `pgtalk-im-service/pgtalk-im-common` | org.springblade:pgtalk-im-common | 聚合 parent | 1 |
| `pgtalk-tool-service` | org.springblade:BladeX-Tool | service root parent | 36 |
| `pgtalk-tool-service/blade-bom` | org.springblade.platform:blade-bom | BOM（版本管理） | 0 |

註：root pom 含 docker registry 等私有設定，未進公開 repo；私有 Nexus 位址亦未寫入。blade-bom 的管理版號已逐一鎖定進各 module。

