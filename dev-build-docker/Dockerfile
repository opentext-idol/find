FROM maven:3-eclipse-temurin-21-alpine

ARG UID=1000

RUN apk add --no-cache npm

RUN adduser find -u $UID -S -D
RUN mkdir -p /find && chown find:users /find
VOLUME /find
WORKDIR /find
USER find
RUN mkdir /home/find/.m2
