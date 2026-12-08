# JavaScript SDK Versioning

The JavaScript Basket Validation SDK follows Semantic Versioning:

- `MAJOR`: incompatible public API or behavior changes.
- `MINOR`: backward-compatible features.
- `PATCH`: backward-compatible fixes.

The `version` in [package.json](package.json) is the JavaScript package source
of truth. It controls the package archive name and `getVersion()` result.

Java and JavaScript releases must use the same version. Run this check before
building a release:

```bash
npm run check:version
```

## Release Process

1. Set the same release version in `java/pom.xml` and `js/package.json`.
2. Add the release notes and date to [CHANGELOG.md](CHANGELOG.md).
3. Run `npm test`.
4. Create the versioned package with `npm pack`.
5. Verify the runtime version with `getVersion()`.
6. Commit the release and create a matching Git tag such as `v1.0.1`.

Development versions may use a suffix such as `1.1.0-beta.1`. Published
release packages must use a stable version.
