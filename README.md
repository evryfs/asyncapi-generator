# asyncapi-generator

![Build](https://img.shields.io/github/actions/workflow/status/evryfs/asyncapi-generator/build.yml?branch=main&label=build)
![Release](https://img.shields.io/github/actions/workflow/status/evryfs/asyncapi-generator/release.yml?branch=main&label=release)
![Maven Central](https://img.shields.io/maven-central/v/dev.banking.asyncapi.generator/asyncapi-generator-maven-plugin)
![AsyncAPI 3.0.x](https://img.shields.io/badge/AsyncAPI-3.0.x-purple)
![License](https://img.shields.io/github/license/evryfs/asyncapi-generator)

`asyncapi-generator` is an independent generator for the
[supported AsyncAPI 3.0.x profile](https://evryfs.github.io/asyncapi-generator/reference/supported-capabilities/).
It produces self-contained bundled AsyncAPI documents, Kotlin and Java models,
schema artifacts, and Spring Kafka producer and consumer interface contracts
from supported YAML and JSON contracts. It does not configure or run Kafka
infrastructure.

This repository is not the
[official AsyncAPI Generator](https://github.com/asyncapi/generator).

## Quick start

With Java 21+ and a small AsyncAPI document at
`src/main/resources/asyncapi.yaml`, follow the
[getting-started tutorial](https://evryfs.github.io/asyncapi-generator/tutorials/getting-started/)
for the complete example document.

Replace `VERSION` in the build-tool examples with the version shown by the
[Maven Central badge](https://central.sonatype.com/artifact/dev.banking.asyncapi.generator/asyncapi-generator-maven-plugin).

### Maven

With Maven 3.9+, add this plugin execution to `pom.xml`:

```xml
<plugin>
    <groupId>dev.banking.asyncapi.generator</groupId>
    <artifactId>asyncapi-generator-maven-plugin</artifactId>
    <version>VERSION</version>
    <executions>
        <execution>
            <id>generate-kotlin-models</id>
            <phase>generate-sources</phase>
            <goals>
                <goal>generate</goal>
            </goals>
            <configuration>
                <generatorName>kotlin</generatorName>
                <inputSpec>${project.basedir}/src/main/resources/asyncapi.yaml</inputSpec>
                <modelPackage>com.example.model</modelPackage>
            </configuration>
        </execution>
    </executions>
</plugin>
```

```shell
mvn generate-sources
```

### Gradle

With Gradle running on Java 21 (see the
[Gradle requirements](https://evryfs.github.io/asyncapi-generator/how-to/gradle/#requirements)),
add this configuration to `build.gradle.kts`:

```kotlin
plugins {
    id("dev.banking.asyncapi.generator") version "VERSION"
}

asyncApiGenerator {
    executions {
        register("models") {
            generatorName.set("kotlin")
            inputSpec.set(file("src/main/resources/asyncapi.yaml"))
            modelPackage.set("com.example.model")
        }
    }
}
```

```shell
./gradlew generateModelsAsyncApi
```

### CLI

The [CLI guide](https://evryfs.github.io/asyncapi-generator/how-to/cli/) covers
portable release archives for Linux, macOS, and Windows, plus direct `java -jar`
execution from Maven Central. With the distribution's `bin` directory on `PATH`,
the command is `asyncapi-gen`. Check the version and generate models:

```shell
asyncapi-gen --version
asyncapi-gen \
  --input-spec src/main/resources/asyncapi.yaml \
  --generator-name kotlin \
  --model-package com.example.model
```

## Frontends

Maven, Gradle, and the CLI expose the same core generation behavior with
frontend-specific configuration and output defaults.

| Frontend | Guide                                                                       | Default generated-file directory            |
|----------|-----------------------------------------------------------------------------|---------------------------------------------|
| Maven    | [Maven how-to](https://evryfs.github.io/asyncapi-generator/how-to/maven/)   | `target/generated-sources/asyncapi`         |
| Gradle   | [Gradle how-to](https://evryfs.github.io/asyncapi-generator/how-to/gradle/) | `build/generated/asyncapi/<execution-name>` |
| CLI      | [CLI how-to](https://evryfs.github.io/asyncapi-generator/how-to/cli/)       | `./generated/asyncapi`                      |

See the
[configuration reference](https://evryfs.github.io/asyncapi-generator/reference/generator-configuration/)
for generator profiles, accepted values, required combinations, and output
configuration.

## Documentation

| Need                                      | Canonical documentation                                                                                       |
|-------------------------------------------|---------------------------------------------------------------------------------------------------------------|
| Complete a first generation run           | [Getting started](https://evryfs.github.io/asyncapi-generator/tutorials/getting-started/)                     |
| Check supported workflows and limitations | [Supported capabilities](https://evryfs.github.io/asyncapi-generator/reference/supported-capabilities/)       |
| Inspect generated artifacts               | [Generated output examples](https://evryfs.github.io/asyncapi-generator/reference/generated-output-examples/) |
| Configure generation                      | [Generator configuration](https://evryfs.github.io/asyncapi-generator/reference/generator-configuration/)     |
| Diagnose failures                         | [Troubleshooting](https://evryfs.github.io/asyncapi-generator/how-to/troubleshooting/)                        |
| Build and contribute                      | [Development setup](https://evryfs.github.io/asyncapi-generator/contributing/development-setup/)              |
| Review licensing terms                    | [Apache License 2.0](LICENSE)                                                                                 |
