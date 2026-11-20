# Run Find

Create a directory for use as the Find home directory, then run:

```
mvn -pl idol spring-boot:run -Dskip.webpack -Ddocker.skip \
    -Dspring-boot.excludes=com.hp.autonomy.frontend.find:core \
    -Dspring-boot.run.additional-classpath-elements=<path_to_repo>/webapp/core/target/classes \
    -Dspring-boot.run.jvmArguments="-Didol.find.home=<path_to_find_home_directory>"
```

This writes a config file in the home directory that you specified. If port 8080 is already in use, you can change the
port by adding `-Dserver.port=<port_number>` to the command above.

## Open Find in your web browser

Navigate to http://localhost:8080 and you should see Find.

## Keep files up to date

You can always rebuild Find by following [[Building Find]] and then run the command above again.  However, depending on
what you've changed, you may be able to test your changes more rapidly.

- **Java**: after making changes, run `mvn compile -pl <changed_module> -Ddocker.skip -Dmaven.compiler.useIncrementalCompilation=false`.
- **idol Webpack files** (JavaScript, HTML): from the `idol` folder, run `npm run watch` and leave it open.
- **core Webpack files**, (JavaScript, HTML): after making changes, run `mvn install -pl core -DskipTests` and then `mvn generate-resources -pl idol`.
- **static resources** (fonts, CSS, LESS, Mustache templates): run `mvn process-resources -pl <changed_module>`.

## Keep configuration up to date

When you change any of the various configuration files in the Find home directory, you can apply them without restarting
Find by using the reloads APIs.  To reload `config.json` changes:

    curl -X POST --cookie 'FINDSESSIONID=<session_id>' http://localhost:8080/api/admin/config/config/reload

To reload changes to anything in `customization`:

    curl -X POST --cookie 'FINDSESSIONID=<session_id>' http://localhost:8080/api/admin/customization/config/reload

You can get `session_id` by logging in to Find and inspecting the cookies in your browser.
