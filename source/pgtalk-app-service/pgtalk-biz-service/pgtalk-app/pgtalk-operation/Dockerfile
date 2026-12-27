FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER pgtalk

RUN mkdir -p /pgtalk/operation

WORKDIR /pgtalk/operation

EXPOSE 8082

ADD ./target/pgtalk-operation.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
