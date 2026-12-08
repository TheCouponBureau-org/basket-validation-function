"use strict";

const fs = require("node:fs");
const path = require("node:path");

const packageMetadata = require("../package.json");
const pomPath = path.resolve(__dirname, "../../java/pom.xml");
const pom = fs.readFileSync(pomPath, "utf8");
const versionMatch = pom.match(
    /<artifactId>basket-validator<\/artifactId>\s*<version>([^<]+)<\/version>/
);

if (!versionMatch) {
    throw new Error("Unable to read the Java SDK version from java/pom.xml.");
}

const javaVersion = versionMatch[1].trim();
if (packageMetadata.version !== javaVersion) {
    throw new Error(
        `SDK version mismatch: JavaScript=${packageMetadata.version}, Java=${javaVersion}`
    );
}

process.stdout.write(`SDK versions aligned at ${packageMetadata.version}\n`);
