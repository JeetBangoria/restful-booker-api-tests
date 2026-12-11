# RESTful Booker API Test Suite

API test automation in **Java 17 + RestAssured + TestNG** against the public
[RESTful Booker](https://restful-booker.herokuapp.com/apidoc/index.html) API.

Covers the full booking lifecycle — auth tokens, create/read/update/patch/delete,
filtered search, content negotiation — plus negative paths, data-driven round-trips
and JSON-schema contract checks. Tests create their own data and clean up after
themselves, so the suite is safe to run against the shared demo API.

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

## How it is organized

```
src/test/java/com/jeetbangoria/restfulbooker/
├── config/      ConfigManager — config.properties with -D system-property overrides
├── specs/       SpecFactory — shared RestAssured request specification
├── client/      AuthClient / BookingClient — thin wrappers over the endpoints
├── model/       Booking, BookingDates, BookingResponse, AuthRequest
├── testdata/    BookingTestData — payload factory methods
└── tests/       TestNG tests, grouped smoke / regression
    ├── auth/    token issuance and bad-credential handling
    └── booking/ CRUD, negative paths, data-driven round-trips, schema contracts
```

| Layer | What it proves |
|---|---|
| `HealthCheckTest` | the API is up before anything else runs |
| `AuthTests` / `AuthNegativeTests` | tokens are issued for valid logins; bad logins return `Bad credentials` and no token |
| `CreateBookingTests` / `GetBookingTests` | creates echo the payload, bookings round-trip, filters find exactly the created record, JSON/XML negotiation works |
| `UpdateBookingTests` / `DeleteBookingTests` | full and partial updates persist, both token-cookie and Basic auth are accepted, deletes remove the record |
| `BookingNegativeTests` | missing records 404, missing auth 403, updates/deletes of nonexistent ids 405, malformed creates are rejected |
| `BookingDataDrivenTests` | boundary values (zero/large prices, unicode names, minimal payloads) round-trip unchanged |
| `BookingContractTests` | responses keep matching the JSON schemas in `src/test/resources/schema/` |

## Notes on the demo API

* RESTful Booker's abuse protection answers booking mutations with `418 I'm a teapot`
  unless the `Accept` header is exactly `application/json`. `SpecFactory` therefore
  sets the header as a plain string instead of RestAssured's `ContentType.JSON`,
  which expands to a compound value.
* The XML representation is served with a `text/html` content type, so the content
  negotiation test asserts the XML body rather than the header.
