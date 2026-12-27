# wdcx-im-mq

Shadow subproject 對應原 Maven module `pgtalk-app-service/pgtalk-commom/wdcx-im-mq`
（org.springblade:wdcx-im-mq:2.9.0.RELEASE）。

這一層做什麼：IM 的 RabbitMQ 通訊抽象——consumer/producer 介面、批次與同步
消費基底、訊息實體（Forward/Im/Notice/OnOffLine）、protostuff 序列化工具
（15 個 Java）。零內部依賴，第二拆。protostuff 原 pom 為 optional，
Gradle 譯為 compileOnly 保持不傳遞。原碼在
`source/pgtalk-app-service/pgtalk-commom/wdcx-im-mq/`（唯讀）。
