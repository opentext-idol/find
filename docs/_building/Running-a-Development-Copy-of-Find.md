---
layout: default
level: basic
title: Running a Development Copy of Find
---

# Getting Started

So you've made some changes to Find and want to test them.  This is the page for you!

You need to understand that before you **start** the Find webapp, you need to choose whether you want to run it against HPE IDOL or Haven OnDemand.

For the purposes of this guide, we're assuming that you've already cloned Find from GitHub and installed all of the dependencies.  If you haven't, go and follow the steps on the [Building Find](https://github.com/hpautonomy/find/wiki/Building-Find) Wiki page.

## Step One: Compile and Install the modules

- `mvn clean install -pl idol -am -DskipTests -Ddocker.skip`

It's important to run the `install` step, as this "installs" the modules to your local Maven repository.  This makes the `core` module available for `idol` to use as a dependency.

## Step Two: Use Spring Boot to run a local server

- Run:

```
mvn -pl idol spring-boot:run -Dskip.webpack -Ddocker.skip \
    -Dspring-boot.excludes=com.hp.autonomy.frontend.find:core \
    -Dspring-boot.run.additional-classpath-elements=<path_to_repo>/webapp/core/target/classes \
    -Dspring-boot.run.jvmArguments="-Didol.find.home=<path_to_find_home_directory>"
```

You will need to create a home directory for Find - have a look at [[Home-directory]].

## Step Three: Open Find in your web browser

- Navigate to http://localhost:8080 and you should see Find.  A config file has been generated in the Find home directory that you specified on the command line in step two.

You now want to read either [[Configuring Find for IDOL]] or [[Configuring Find for Haven OnDemand]] to get Find configured.

## Step Four: Keep files up to date

- **Java**: after making changes, run `mvn compile -pl <changed_module> -Ddocker.skip -Dmaven.compiler.useIncrementalCompilation=false`.
- **idol Webpack files** (JavaScript, HTML): from the `idol` folder, run `npm run watch` and leave it open.
- **core Webpack files**, (JavaScript, HTML): after making changes, run `mvn install -pl core -DskipTests` and then `mvn generate-resources -pl idol`.
- **static resources** (fonts, CSS, LESS, Mustache templates): run `mvn process-resources -pl <changed_module>`.
