# libs/bank — 銀行 SDK jar（真品）

來源：Sit 交付壓縮檔 `pgtalk-app-service/pgtalk-biz-service/部署/信用卡依赖包/`。
Sit 2026-12-28 明確授權放入公開 repo，理由：前公司約 2024 已倒閉、
此為 2023 舊版 jar 已過時效。

| 檔案 | 原 Maven 座標 |
|---|---|
| posapi_mac_j_npg.jar | com.ctbc.bank:posapi_mac_j_npg:1.0 |
| newposapi_j_npg.jar | com.ctbc.bank:newposapi_j_npg:1.0 |
| ApiClient.jar | com.dxc.epos:client:1.0 |

使用處：pgtalk-creditcard-starter（三件）、pgtalk-activity（ctbc 兩件，
原 pom 宣告）。先前以 modules/bank-sdk-mock-stub 簽名 stub 替代，
真 jar 放入後 stub 已移除退場。
