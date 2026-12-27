FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER pgtalk

RUN mkdir -p /pgtalk/user-auth

WORKDIR /pgtalk/user-auth

EXPOSE 8100

ADD ./target/pgtalk-user-auth.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
