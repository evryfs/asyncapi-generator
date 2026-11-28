# Contributing to AsyncAPI Generator

Thank you for your interest in contributing to the AsyncAPI Generator project! We welcome contributions from the community to help make this tool better.

## Getting Started

1.  **Fork the Repository:** Click the "Fork" button on the top right of the repository page.
2.  **Clone Your Fork:**
    ```bash
    git clone https://github.com/YOUR_USERNAME/asyncapi-generator.git
    cd asyncapi-generator
    ```
3.  **Set Up Environment:** Ensure you have Java 21+ and Maven 3.9+ installed.
    ```bash
    mvn clean install
    ```

## Development Workflow

### Project Structure
- `asyncapi-generator-core`: The core library containing the reader, parser, validator, bundler, and generator.
- `asyncapi-generator-cli`: The Command Line Interface.
- `asyncapi-generator-maven-plugin`: The Maven plugin.
- `asyncapi-generator-gradle-plugin`: The Gradle plugin.
- `asyncapi-generator-system-test`: End-to-end scenarios that run every frontend; built only with the `system-test` profile.

### Code Style
- Follow the [code conventions](docs/contributing/code-conventions.md). ktlint and detekt check the mechanical parts in every build.
- Format your code before submitting: `mvn ktlint:format`.

### Testing
- **Core tests stay lean:** one test per behaviour, with no overlapping coverage. Add a test for every new feature or bug fix.
- **System tests own end-to-end coverage:** the `asyncapi-generator-system-test` module runs every scenario through every frontend and is deliberately generous. Do not change existing scenarios to fix a bug; add a new one.
- **Plugin modules** (CLI, Maven, Gradle) keep only a few sanity tests.
- **Run tests:** `mvn test`. [Development setup](docs/contributing/development-setup.md) describes the fast core loop and how to run and add system-test scenarios.

## How to Contribute

### Reporting Bugs
If you find a bug, please open an issue on GitHub. Include:
- A clear description of the issue.
- A minimal reproduction (e.g., a sample AsyncAPI YAML file).
- Steps to reproduce.

### Suggesting Enhancements
We love new ideas! Open an issue to discuss your proposal before starting implementation.

### Submitting Pull Requests
1.  Create a new branch for your feature or fix: `git checkout -b feature/my-new-feature`
2.  Commit your changes with a conventional commit message, `<type>: <short lowercase sentence>`, for example `git commit -am 'feat: add a model annotation setting'`.
3.  Push to the branch: `git push origin feature/my-new-feature`
4.  Open a Pull Request against the `main` branch.
