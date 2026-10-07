# geoserver-plugin-apikey
Apikey plugin as thirdparty GeoServer plugin

ApiKey Plugin
=============

Api Key plugin is created as thirdparty GeoServer plugin.
So, it is not included inside actual GeoServer source.
Then, the plugin can be built without building GeoServer 
itself same time.

GeoServer plugin
================

GeoServer plugins can be built by using Maven.
Browse plugin folders to find *pom.xml* and use Maven to compile plugin jar.
Use Maven in the *pom.xml* folder:
*mvn clean install*

Notice, jar-files are created to *target*-folder.

When jar-file is compiled, you can copy-paste it into *webapps\geoserver\WEB-INF\lib* -folder
of GeoServer. Then, the plugin is automatically taken into use after GeoServer is restarted.

*Notice*, if GeoServer is updated to a new version, you may also want to update GeoServer version
and plugin version information in *pom.xml* file and recompile the plugin for new GeoServer version.

GS3 development
===============

The current branch targets GeoServer 3.1.0-SNAPSHOT and Jakarta Servlet.
Build with Java 21 and Maven 3.9 or newer. GeoServer snapshot dependencies must
be available in the local Maven repository or the configured snapshot repository.
Run `mvn clean package` to execute the tests and build the plugin and source JARs.

The API key comes from the `fmi-apikey` request header. Backlinks receive the
`/fmi-apikey/<key>` prefix once; URL authority, escaped paths, query and fragment
are preserved. External links are unchanged. The `omit-fmi-apikey` header omits
the key unless its value is `0` or `false`.
