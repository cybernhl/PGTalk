FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER pgtalk

RUN mkdir -p /pgtalk/p2p

WORKDIR /pgtalk/p2p

EXPOSE 9005

ADD ./target/wdcx-im-dispatcher-p2p.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
