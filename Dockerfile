FROM eclipse-temurin:21-jdk AS build
ADD https://github.com/sbt/sbt/releases/download/v1.12.5/sbt-1.12.5.tgz /tmp/sbt.tgz
RUN tar xzf /tmp/sbt.tgz -C /opt
WORKDIR /app
COPY project/build.properties project/plugins.sbt project/
COPY build.sbt .
RUN /opt/sbt/bin/sbt update
COPY src/main src/main
RUN /opt/sbt/bin/sbt assembly

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/scala-3.3.6/Compilador.jar .
COPY CeIVM-cei2011.jar .
ENTRYPOINT ["sh", "-c", "java -jar Compilador.jar \"$1\" /tmp/out.asm && [ -f /tmp/out.asm ] && java -jar CeIVM-cei2011.jar /tmp/out.asm", "minijava"]
