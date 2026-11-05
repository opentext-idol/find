# Docker build setup

This directory contains a Docker Compose setup for building the Find `webapp` Maven project
inside a container, so that you don't need to install Java, Maven or Node/npm locally in order
to build the application.

## Usage

Run the build from this directory with:

```bash
docker compose up --build
```

By default, this builds Find without running tests.

- As part of the build, the Docker image `dev/frontend/find-build:latest` is created.  
- By default, the Docker container is given read-write access to the current user's Maven/npm
  settings and cache, and the Find repository.

### Environment variables

The following environment variables can be used to customise the build:

- `MAVEN_CONFIG` - the path to the Maven configuration directory on the host; defaults to
  `${HOME}/.m2`.
- `MAVEN_SETTINGS` - the path to the Maven `settings.xml` file to use; defaults to
  `${MAVEN_CONFIG}/settings.xml`.
- `MAVEN_CACHE` - the path to the Maven cache directory on the host; defaults to
  `${MAVEN_CONFIG}/repository`.
- `NPM_CONFIG` - the path to the npm user config (`.npmrc`) file to use; defaults to
  `${HOME}/.npmrc`.
- `NPM_CACHE` - the path to an npm cache directory on the host; defaults to `${HOME}/.npm`.
- `MAVEN_COMMAND` - overrides just the Maven goals/arguments that are run; defaults to
  `clean install -pl idol -am -DskipTests -Ddocker.skip`.
- `COMMAND` - overrides the full command that is run in the container. Defaults to
  `mvn clean install -pl idol -am -DskipTests -Ddocker.skip`.
- `UID` - the user and group ID to run the container as. These default to current user,
  but should be changed if the Maven/npm settings and cache files or the Find repository files are
  owned by a different user.

All of these directories and files must exist on the host before running, even if the defaults are used.
