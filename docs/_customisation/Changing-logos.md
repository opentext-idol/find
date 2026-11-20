Find has several "OpenText" and "Find" logos.  To change them, you can use the Customizations page when logged in as an administrator (see the [Find Administration Guide](https://www.microfocus.com/documentation/idol/) for more details).

# Adjust the styling

If the logos don't display correctly, you might need to adjust the CSS.

Navigate to [core/src/main/public/static/css](https://github.com/opentext-idol/find/tree/master/webapp/core/src/main/resources/less) and search for `@{publicApiPath}/customization/logo/`.  Identify the rules that control the logo(s) you have replaced, and adjust the `width` and `height` to match the dimensions of the image.
