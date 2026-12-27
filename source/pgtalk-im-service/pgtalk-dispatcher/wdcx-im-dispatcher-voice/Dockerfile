FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER pgtalk

RUN mkdir -p /pgtalk/voice

WORKDIR /pgtalk/voice

EXPOSE 9007

ADD ./target/wdcx-im-dispatcher-voice.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
