# Maven modules

Find consists of the following Maven modules:

- `api-contract` contains the OpenAPI specification for the REST API.
- `frontend` owns the NPM dependencies. When built, it installs `node_modules` and packages it as a jar, which `core` and `idol` consume as a build input. The jar is installed locally but never deployed.
- `core` contains the core application components. When built, it creates a jar used by the `idol` module, plus a `frontend`-classified jar holding its Javascript for webpack to bundle.
- `idol` contains the IDOL-specific code and builds the web application.
- `on-prem-dist` is responsible for packaging the IDOL artifacts into a zip file for distribution.

# Technologies

A list of the major technologies used in Find.

## Build

- [Maven](https://maven.apache.org/) is used for Java compilation and constructing the .war files.
- [webpack](https://webpack.js.org/) bundles the frontend's JavaScript, run automatically as part of the Maven `compile` phase (see `idol/webpack.config.js`).
- [NPM](https://www.npmjs.com/) is used to manage frontend dependencies (i.e. JavaScript libraries, mostly).
- [less4j](https://github.com/SomMeri/less4j) compiles the LESS in `core/src/main/resources/less` into CSS, in the running application at startup rather than at build time.

## Backend (Java)

- **Spring Framework**, **Spring Boot**, **Spring Security** - REST API (embedded Tomcat HTTP server)
- **H2**, **Hibernate**, **Flyway** - database engine, persistence layer, schema management; the database stores saved searches
- **ACI API** - primary OpenText library for communicating with IDOL components, used alongside many other libraries
- **Haven Search Components** - OpenText library containing a lot of additional functionality for working with IDOL, shared between multiple OpenText products
- **JUnit 4**, **Mockito**, **Docker** - testing

## Frontend (JavaScript)

- **Backbone** - MVC framework
- **Bootstrap 3** - CSS framework
- **jQuery 3**
- **D3 3**, **Raphael** - to render visualizations
- **Grunt**, **Jasmine** - testing

# Systems

## Security

There are multiple authentication options:
- Find uses IDOL Community directly (`IdolSecurityCustomizerImpl`).
- An HTTP reverse proxy handles authentication; Find is informed of the user's identity and still queries against Community.
- Find is configured with a fixed user (no login required); Find queries against Community using that user.

Find queries Community for the user's security info, and uses this when communicating with other IDOL components, such as Content and Answer Server.

User roles from Community are used to authorise users to call APIs. This is done by request path (`IdolSecurity`), e.g. only users with the admin role can use APIs under `/api/admin/`.

## Persistence

Saved searches are stored in a SQL database.

- The database engine is H2, which is saved in a single file on the local disk (there's currently no official support
  for distributed databases).
- The schema is managed using Flyway. `FlywayIdolConfigUpdateHandler` performs a repair and migrate when Find starts or
  the config is loaded (via reload or update API).
- Hibernate is used for database entity definitions, and Spring's `CrudRepository` is used to generate beans for
  managing stored data.
- The database isn't used (services and Flyway migrations disabled) when BI mode is disabled (via system property
  `idol.find.enableBi`).

## Configuration

Find is configured through the Find home directory - `config.json` and various JSON files in `customization`. (There are
other means of configuring Find, such as system properties, covered elsewhere). Config files are managed using
`ConfigFileService`, `Config`, and various implementing classes, mostly in the `configuration-impl` library. This
supports:

- Reloading configuration. This triggers Flyway migrations but no other bean reloads - components must read config from
  the service every time it's needed, not cache config-derived data.
- Merging multiple configurations. This is used to fill in defaults from `defaultIdolConfigFile.json`.
- Secrets management - omit, encrypt/decrypt, or hash. Config sent to the frontend has no secrets; config on disk has
  encrypted secrets. Encryption uses a hardcoded key in `TextEncryptorPasswordFactory` - so should be thought of as
  obfuscation, not encryption.
- Two hierarchical validation systems: `ConfigurationComponent#basicValidate` and `ValidationService`.
  - `basicValidate` is called when loading config from disk, including after updating the config through the API.
  - `ValidationService` uses registered `Validator` beans, and is called before updating the config through the API.

The config includes frontend settings as well as backend settings. The frontend can largely request and update the full
config file.

## IDOL components

- 'Internal' IDOL databases are ignored.

### Query manipulation

Find routes queries through `QueryExecutor` to enable re-running queries for various purposes.

- **Spellcheck**: `QueryResponseParserImpl#parseQueryResults` re-runs a query when IDOL suggests a corrected spelling.
- **Invalid blacklist**: `FindQueryExecutor` re-runs a query when the initial QMS query fails because the blacklist is
  invalid.
- **Query manipulation**: `AciServiceRetrieverImpl` routes queries to QMS or content according to the requested 'query 
  type'.

### Question-answer

Question-answer functionality shows up in 3 places:

- When Answer Server is enabled, Find sends all queries to `action=Ask` and shows any answers returned above the query
  results List view. Find sends a `security_info` property in the `CustomizationData` to restrict document access to 
  the current user.
- When a `conversationSystemName` is configured, Find shows a chat button on the bottom-right, which opens up a chat
  window. This uses `action=Converse` against Answer Server. Find configures a `SECURITY_INFO` property using
  `action=ManageResources` to restrict document access to the current user.
- When `entitySearch` is enabled, Find shows a chat box at the bottom of entity popup windows. The conversation here
  includes the relevant entity in its context.

### Document viewing

There are 3 document viewing modes:

- **UNIVERSAL**: Find sends the document's reference field value to View Server. This is also used for subdocuments
  regardless of viewing mode configuration. The reference field used is defined in Find's `config.json`.
- **FIELD**: If the document has a value for the configured `view.referenceField` field, this is sent to View Server.
  Otherwise, Find returns the document content from Content.
- **CONNECTOR**: If the document has a `AUTN_IDENTIFIER` and `AUTN_GROUP` field values, a Connector `action=View` URL is
  constructed and this URL is sent to View Server. Otherwise, Find returns the document content from Content.

Subdocument viewing (i.e. documents embedded in the View Server HTML output) is proxied through the Find API using 
`part=SUBDOCUMENT`. The API ensures this happens for any level of embedded document by adding a `UrlPrefix` parameter
pointing to itself for both `part=DOCUMENT` and `part=SUBDOCUMENT`.

Viewing parameters include: `NoACI=true`, `EmbedImages=true`, `StripScript=true`, `OriginalBaseUrl=true`.

## Logging

Logging uses Logback (`logback-spring.xml`). Logging is controlled using the 'marker' concept via our Java Logging library
(`LogbackMarkerFilter`).

- `logback-spring.xml`
- **Request logging**: `TomcatAccessLogValve` is registered with the Tomcat container (`AppConfiguration`) (marker:
  `LogbackMarkerFilter`).
- **IDOL request logging**: the haven-search-components library injects logging code to ACI API usages using AspectJ
  (`IdolLoggingAspect`) (marker: `IDOL`).
- **Auditing**: certain events are logged using the `AUDIT` marker: live config reload/update; failed document viewing.

## Frontend MVC

Find uses Backbone for MVC.

- `find-base-collection.js` is a Backbone Collection base type which configures requests appropriately for the Find API,
  disallows simultaneous fetches, and exposes synchronization status.
- `model-registry.js` holds core collections shared between multiple components (models defined in `app.js`,
  `idol-app.js`).
- `pages.js` constructs and renders the main page views (e.g. search, settings), passing in the collections from 
  `ModelRegistry` they require (pages defined in `idol-app.js`). Also handles routing via `route:page` events.
- `router.js` and `router-constructor.js` define aliases for internal page changes, and support URL query parameters for
  starting Find on a certain page or with certain search filters.

# Additional documentation

- `idol/src/main/resources/config.schema.json` is a JSON schema for the configuration file. This is shipped in the `idol` JAR.
- As mentioned aboved, the `api-contract` module contains an OpenAPI specification for the REST API. This is also shipped in the `com.hp.autonomy.frontend.find:core:<version>:yaml:openapi` JAR as a single file.
