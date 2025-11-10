FROM maven:3.8.3-openjdk-17-slim as build-custommapper
COPY ./src/Juga.CustomClaimMapper/pom.xml /usr/src/app/pom.xml
RUN mvn -X dependency:resolve-plugins dependency:resolve -f /usr/src/app/pom.xml -B
COPY ./src/Juga.CustomClaimMapper/src /usr/src/app/src
RUN mvn -X -f /usr/src/app/pom.xml package

FROM maven:3.8.3-openjdk-17-slim as build-edevletsocial
COPY ./src/Juga.EDevlet.Socialmedia/pom.xml /usr/src/app/pom.xml
RUN mvn -X dependency:resolve-plugins dependency:resolve -f /usr/src/app/pom.xml -B
COPY ./src/Juga.EDevlet.Socialmedia/src /usr/src/app/src
RUN mvn -X -f /usr/src/app/pom.xml package

FROM maven:3.8.3-openjdk-17-slim as build-edevletmapper
COPY ./src/Juga.EDevletMapper/pom.xml /usr/src/app/pom.xml
RUN mvn -X dependency:resolve-plugins dependency:resolve -f /usr/src/app/pom.xml -B
COPY ./src/Juga.EDevletMapper/src /usr/src/app/src
RUN mvn -X -f /usr/src/app/pom.xml package

FROM maven:3.8.3-openjdk-17-slim as build-loginspi
COPY ./src/Juga.SPI/pom.xml /usr/src/app/pom.xml
RUN mvn -X dependency:resolve-plugins dependency:resolve -f /usr/src/app/pom.xml -B
COPY ./src/Juga.SPI/src /usr/src/app/src
RUN mvn -X -f /usr/src/app/pom.xml package

FROM quay.io/keycloak/keycloak:26.0.5

COPY ./themes/ /opt/keycloak/themes/

COPY --from=build-custommapper /usr/src/app/target/keycloak-customProtocolMapper-1.0-SNAPSHOT.jar /opt/keycloak/providers/
COPY --from=build-edevletsocial /usr/src/app/target/keycloak-social-edevlet.jar /opt/keycloak/providers/
COPY --from=build-edevletmapper /usr/src/app/target/keycloak-eDevletMapper-1.0-SNAPSHOT.jar /opt/keycloak/providers/
COPY --from=build-loginspi /usr/src/app/target/keycloak-JUGA-SPI-1.0-SNAPSHOT.jar /opt/keycloak/providers/

COPY ./mssql-jdbc/ /opt/keycloak/providers/
COPY ./Configuration/cache-ispn-jdbc-ping.xml /opt/keycloak/conf/cache-ispn-jdbc-ping.xml