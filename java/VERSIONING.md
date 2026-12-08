# Java SDK Versioning

The Java Basket Validation SDK follows Semantic Versioning:

- `MAJOR`: incompatible public API or behavior changes.
- `MINOR`: backward-compatible features.
- `PATCH`: backward-compatible fixes.

The `<version>` in [pom.xml](pom.xml) is the single source of truth. Maven uses
it for the JAR filename, manifest `Implementation-Version`, and the filtered
runtime version resource.

## Release Process

1. Set the next version:

   ```bash
   mvn versions:set -DnewVersion=1.0.1 -DgenerateBackupPoms=false
   ```

2. Add the release notes and date to [CHANGELOG.md](CHANGELOG.md).
3. Run the applicable automated tests.
4. Build the versioned JAR:

   ```bash
   ./build-jar.sh
   ```

5. Verify the runtime version with `BasketValidationSdk.getVersion()`.
6. Commit the release and create a matching Git tag such as `v1.0.1`.

Development versions may use a suffix such as `1.1.0-SNAPSHOT`. Published
release JARs must use a stable version without `-SNAPSHOT`.
