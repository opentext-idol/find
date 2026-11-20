# Requirements

Building Find requires the following to be installed:

* [Git](https://git-scm.com/)
* [Apache Maven 3](http://maven.apache.org) (Hint: make sure the `mvn` executable is in your `PATH` environment variable)
* [NodeJS](http://nodejs.org) >= 20, with NPM >= 10
* [Java 17 JDK](https://openjdk.org/) or later

Alternatively, you can run the build in Docker - see [dev-build-docker](https://github.com/opentext-idol/find/blob/master/dev-build-docker).

# Get the code

First, we use Git to clone Find from GitHub. From your command line, run:

`git clone https://github.com/opentext-idol/find.git`

By default, this will create a folder called `find` with the `master` branch checked out. Inside this folder will be a `webapp` directory containing the Maven project.

Change your current directory to be the new `webapp` folder:

`cd find/webapp`

# Store the Git commit hash

Find accepts a token for use as a "cache-buster" - all static files (CSS, JavaScript, HTML templates, etc) are "stamped" with it as part of the build process. Typically we should use the Git commit hash for this, so that with every new build all the file names change, and browsers don't use old, cached versions of the code.

From Bash, run the following command:

    GIT_COMMIT=`git rev-parse --short HEAD`

You can check that this worked by running `echo $GIT_COMMIT` - this should print out the hash.

# Build the application

Run the following command:

    mvn clean install -pl on-prem-dist -am -DskipTests -Ddocker.skip -Dapplication.buildNumber=$GIT_COMMIT

(`$GIT_COMMIT` assumes that you followed the steps in the "Store the Git commit hash" section and chose to call your variable `GIT_COMMIT`)

You should see lots of scrolling text, followed by a large `BUILD SUCCESS` message. This might take a few minutes!

# Output files

- `idol/target/find.war` - this is the built Find application.
- `on-prem-dist/target/find-*.zip` - this is a ZIP archive containing `find.war` and some scripts for running Find as a service.
- `api-contract/target/api-contract-*.jar` - this is a JAR file containing the OpenAPI contract for the Find REST API. This can be used by third party applications or tools to understand or interact with the Find backend.

# Run the tests

To run the build with unit tests:

    mvn clean install -pl idol -am -DskipITs -Ddocker.skip -Dapplication.buildNumber=$GIT_COMMIT

Integration tests use various IDOL components. The Maven build can deploy these components to Docker. With Docker
installed:

    mvn clean install -pl on-prem-dist -am -Dapplication.buildNumber=$GIT_COMMIT

This will download Docker images, start containers, run integration tests, and stop and remove the containers. If this
doesn't work, you may need to set the `DOCKER_HOST` environment variable to point at the Docker server.

The following will start the Docker containers but not stop them again, without running tests:

    mvn clean integration-test -Pfixed-docker-ports -pl idol -am -DskipTests -Dapplication.buildNumber=$GIT_COMMIT

Then you can quickly run individual tests in your IDE against the running Docker containers.

# Production build

To optimize the JavaScript and CSS resources, run Maven with the `production` profile, like so:

    mvn clean install -Pproduction -pl on-prem-dist -am -DskipTests -Ddocker.skip -Dapplication.buildNumber=$GIT_COMMIT
