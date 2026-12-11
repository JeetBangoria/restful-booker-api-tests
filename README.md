# RESTful Booker API Test Suite

API test automation in **Java 17 + RestAssured + TestNG** against the public
[RESTful Booker](https://restful-booker.herokuapp.com/apidoc/index.html) API.

## Running the tests

```bash
mvn test
```

Point the suite at a different environment without editing files:

```bash
mvn test -Dbase.uri=https://your-environment.example.com
```

Test reports land in `target/surefire-reports/`. CI runs the suite on every push and
pull request and uploads the reports as build artifacts.

## Layout

| Path | Purpose |
|---|---|
| `config/ConfigManager` | classpath config with `-D` system-property overrides |
| `specs/SpecFactory` | shared RestAssured request specifications |
| `tests/` | TestNG tests, grouped `smoke` / `regression` |
| `src/test/resources/testng.xml` | suite definition run by Surefire |
