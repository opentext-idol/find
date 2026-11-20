# Building Find

Follow the steps on the [[Building Find]] guide to compile your copy of the application. Take a copy of the `find.war`
file - this is the application that you're going to run.

When building, you should specify the Maven `production` profile with `-Pproduction` to run the JavaScript and CSS
optimizations.

# Run the application

Create a directory for use as the Find home directory, then run:

`java -jar find.war -Didol.find.home=<path_to_find_home_directory>`.

This writes a config file in the home directory that you specified. If port 8080 is already in use, you can change the
port by adding `-Dserver.port=<port_number>` to the command above.

## Open Find in your web browser

Navigate to http://localhost:8080 and you should see Find.
