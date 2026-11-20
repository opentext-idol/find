If you want to translate/localize/internationalize Find into another language, this article is for you!

# How language bundles in Find work

Locale bundles are bundled by webpack, and locale selection happens with a small helper,
[`jsWhatever/select-locale`](https://github.com/opentext-idol/jsWhatever/blob/master/src/js/select-locale.js). Each
translatable area of Find has a JavaScript module (e.g. `find/nls/bundle`, `find/nls/indexes`) that uses `select-locale`
to pick and merge the right locale modules for the current browser locale.

# Adding a new language bundle

1. Locate the Find i18n bundle directories:
   - [core/src/main/public/static/js/find/nls]()
   - [idol/src/main/public/static/js/find/nls]()
   - [idol/src/main/public/static/js/find/idol/nls]()
2. Open each bundle file, e.g. `bundle.js` or `indexes.js`, and add a new entry for your locale's bundle module in the
   object passed to `selectLocale()`. The key should be the [RFC 1766](https://www.ietf.org/rfc/rfc1766.txt) language
   tag (e.g. `fr-ca` for French (Canadian), `nv` for Navajo, etc).
3. Copy each `root` directory and give your copies the same name as the language tag you have added to the JavaScript
   files, e.g. `fr-ca`.
4. Open and edit all of the JavaScript files in each new folder. Replace the string values with your translations. Make
   sure that you match up all `"` and `'` characters, and preserve placeholders like `{0}` and `{1}`.
5. Build and deploy Find. Your translation is now available!

# Replacing the default language bundle

The `root` language bundle is used as a default. Changing the default strings is as simple as editing the root bundle.
Similar to steps 4 and 5 above, just edit the JavaScript files in each `root` directory.
