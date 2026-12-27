# bank-sdk-mock-stub（MOCK）

這一層做什麼：中信/敦陽銀行專有 SDK（com.hyweb.posapi_npg、com.dxc.epos.api）
的**簽名 stub**，只讓 pgtalk-creditcard-starter 等 blocked module 能編譯與試跑
理解現況。所有方法回傳 dummy 值，**不實作真實加解密/支付**，不可用於生產。
真實部署需私有 repo 放入原 jar 後移除本 stub。
