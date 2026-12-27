FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER pgtalk

RUN mkdir -p /pgtalk/connection

WORKDIR /pgtalk/connection

EXPOSE 9000 9092

ADD ./target/wdcx-im-connection.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-Dim.service.socket=9092", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
