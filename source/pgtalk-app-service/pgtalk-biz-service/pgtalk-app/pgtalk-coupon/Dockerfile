FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER pgtalk

RUN mkdir -p /pgtalk/coupon

WORKDIR /pgtalk/coupon

EXPOSE 8092

ADD ./target/pgtalk-coupon.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
