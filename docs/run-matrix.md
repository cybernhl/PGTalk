# PGTalk run 矩陣（35 入口）

Mock-first：真實 service containers（nacos/redis/mysql/rabbitmq/mongo）+ dummy 設定，Sentinel/Boot Admin/第三方 mock 或停用。run-verified = Started log + HTTP 回應 + Python smoke；業務正確性不宣稱。

| 服務 | 批次 | 狀態 | 證據 |
|---|---|---|---|
| blade-auth | batch3-admin-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-blade-auth） |
| blade-gateway-admin | batch1-ops | run-verified | Started+HTTP+smoke OK（ci-run-blade-gateway-admin） |
| blade-admin | batch1-ops | run-verified | Started+HTTP+smoke OK（ci-run-blade-admin） |
| blade-develop | batch1-ops | run-verified | Started+HTTP+smoke OK（ci-run-blade-develop） |
| blade-flow-design | batch1-ops | run-verified | Started+HTTP+smoke OK（ci-run-blade-flow-design） |
| blade-flow | batch3-admin-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j+Flowable schema（ci-run-blade-flow） |
| blade-log | batch1-ops | run-verified | Started+HTTP+smoke OK（ci-run-blade-log） |
| blade-report | batch1-ops | run-verified | Started+HTTP+smoke OK（ci-run-blade-report） |
| blade-resource | batch1-ops | run-verified | Started+HTTP+smoke OK（ci-run-blade-resource） |
| blade-swagger | done | run-verified | health UP, doc.html 200, Nacos healthy（master 6abf0b8） |
| blade-turbine | batch1-ops | run-verified | Started+HTTP+smoke OK（ci-run-blade-turbine） |
| blade-xxljob-admin | batch1-ops | run-verified | Started+HTTP+smoke OK（ci-run-blade-xxljob-admin） |
| blade-xxljob | batch1-ops | run-verified | Started+HTTP+smoke OK（ci-run-blade-xxljob） |
| blade-desk | batch3-admin-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-blade-desk） |
| blade-system | batch3-admin-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-blade-system） |
| blade-user | batch3-admin-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-blade-user） |
| blade-gateway-app | batch1-ops | run-verified | Started+HTTP+smoke OK（ci-run-blade-gateway-app） |
| pgtalk-activity | batch4-app-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-pgtalk-activity） |
| pgtalk-coupon | batch4-app-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-pgtalk-coupon） |
| pgtalk-feed | batch4-app-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-pgtalk-feed） |
| pgtalk-friend | batch4-app-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-pgtalk-friend） |
| pgtalk-group | batch4-app-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-pgtalk-group） |
| pgtalk-live | batch4-app-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-pgtalk-live） |
| pgtalk-movie | batch4-app-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-pgtalk-movie） |
| pgtalk-operation | batch4-app-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-pgtalk-operation） |
| pgtalk-user-auth | batch4-app-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-pgtalk-user-auth） |
| pgtalk-user | batch4-app-biz | run-verified | Started+HTTP+smoke OK, MariaDB4j（ci-run-pgtalk-user） |
| wdcx-im-admin | batch5-blocked | run-verified | Started+HTTP+smoke OK, bank mock stub（當時；2026-12-28 起改真 jar，見 HISTORY） |
| wdcx-im-dispatcher-group | batch2-im | run-verified | Started+HTTP+smoke OK（ci-run-wdcx-im-dispatcher-group） |
| wdcx-im-dispatcher-p2p | batch2-im | run-verified | Started+HTTP+smoke OK（ci-run-wdcx-im-dispatcher-p2p） |
| wdcx-im-dispatcher-sys | batch2-im | run-verified | Started+HTTP+smoke OK（ci-run-wdcx-im-dispatcher-sys） |
| wdcx-im-dispatcher-voice | batch2-im | run-verified | Started+HTTP+smoke OK（ci-run-wdcx-im-dispatcher-voice） |
| wdcx-im-connection | batch2-im | run-verified | Started+HTTP+smoke OK（ci-run-wdcx-im-connection） |
| wdcx-im-push | batch2-im | run-verified | Started+HTTP+smoke OK, provider mock（ci-run-wdcx-im-push） |
| wdcx-im-store | batch2-im | run-verified | Started+HTTP+smoke OK（ci-run-wdcx-im-store） |
