# Theme Park Queue — Operations Decision Support

COMP603 / ENSE600 — Program Design & Construction — 2026 CJLU

Project 1 built a console simulator of one operating day at a theme park. Project 2
keeps the same topic and turns it into a desktop application: a Swing interface, an
embedded Apache Derby database, a layered architecture and a JUnit test suite.

## What the system does

The Swing application opens on an operations hub: a three-step workflow ribbon
and six clickable cards, one for each destination in the console.

A park planner configures a day (day length, arrival rate, random seed, arrival
pattern, queue policy), can give any ride a daily operating window so that a
maintenance break is part of the simulation, watches the queues while the day is
simulated minute by minute, or runs all three queue policies with one click.
The comparison screen puts the policies in three cards, overlays their hourly
waiting curves and names the best policy in plain language. Then it gets a report per ride: guests boarded, guests who gave up,
average and longest wait, and the share of seats actually filled. Every finished
day is stored in the database, so runs can be reopened later and compared side by
side to decide which queue policy serves guests best.

## Build and run

The project is a standard Maven project. It needs a JDK 17 or newer and nothing
else — no database server, no manual schema, no extra JAR files.

```
./mvnw clean test        # build and run all 97 tests
./mvnw exec:java         # start the graphical application
./mvnw exec:java -Dexec.args="--console"   # start the console interface instead
```

The first launch creates `db/parkdb` and fills it with the four standard rides.
Deleting that folder resets the application to its initial state.

## Architecture

Three layers, one direction of dependency: interface → service → data access →
database. Nothing in the domain or the data layer knows that a window exists.

| Package | Responsibility |
| --- | --- |
| `com.cjlu.park.gui` | Swing screens, theme, dialogs. No SQL, no simulation rules. |
| `com.cjlu.park.service` | `ParkService` (ride rules), `SimulationService` (runs), `PolicyFactory` |
| `com.cjlu.park.dao` | `RideDao` / `RunDao` interfaces and their JDBC implementations |
| `com.cjlu.park.db` | `Database` (connection factory), `SchemaBootstrap` (DDL + seed) |
| `com.cjlu.park.engine` | `SimulationEngine`, `Park`, clock, visitor factory |
| `com.cjlu.park.domain` | `Ride` hierarchy, `Ticket` hierarchy, `Visitor`, states |
| `com.cjlu.park.policy` | Queue policies and admission rules (strategy pattern) |
| `com.cjlu.park.observe` | `SimulationObserver`, `StatsCollector` |
| `com.cjlu.park.model` | Value types shared by the layers (`RideDefinition`, `RunSummary`, `RideStats`) |

### Design patterns

- **MVC** — the Swing panels are views, `MainFrame` coordinates them, the service
  layer holds the behaviour, and `RunRecord` / `RideStats` are the model the views read.
- **DAO** — `RideDao` and `RunDao` hide Derby completely; `JdbcRideDao` and
  `JdbcRunDao` are the only classes that contain SQL.
- **Singleton** — `Database.getDefault()` is the single connection factory.
- **Factory** — `RideFactory` turns a stored row into the right `Ride` subclass;
  `PolicyFactory` turns a label into a strategy; `VisitorFactory` creates guests.
- **Strategy** — `QueuePolicy` (FIFO, FastPass ratio, VIP first) and
  `ArrivalStrategy` (uniform, Poisson) are swappable without touching the engine.
- **Observer** — the engine reports arrivals, boardings and abandoned queues to
  `StatsCollector` and to the live screen; the engine knows only the interface.
- **Mediator** — `MainFrame` passes an engine from the setup screen to the run
  screen and a finished `RunRecord` to the result screen, so no screen references another.

## Database

Apache Derby, embedded mode, JDBC, reached only through the DAO layer.

| Table | Contents |
| --- | --- |
| `rides` | ride configuration edited on the Rides screen: capacity, restrictions, whether it runs today and its opening window; read at the start of every run |
| `runs` | one row per simulated day: settings, seed, finish time, headline figures |
| `ride_results` | per-ride figures of a run, foreign key to `runs` with cascade delete |
| `run_buckets` | one row per hour of a run: arrivals, boardings, abandoned guests and waiting time, used by the hourly chart |

The bootstrap also upgrades a database created by the previous version: if the
`rides` table has no operating-window columns yet they are added on start-up, so
an existing park keeps its data without a manual migration.

Reads: rides by name/id, all rides, run history (newest first), one run with its
per-ride and per-hour rows, average wait grouped by policy, run count.
Writes: insert/update/delete ride, insert run with its per-ride and per-hour rows
(one transaction), delete run.

## Tests

`./mvnw test` runs 97 JUnit 4 cases. The ones written for Project 2:

| Test class | Covers |
| --- | --- |
| `JdbcRideDaoTest` | seeding, generated keys, update, delete, duplicate name |
| `JdbcRunDaoTest` | round trip, newest-first history, cascade delete, policy averages, rollback of a half-written run |
| `ParkServiceTest` | unique names, renaming, the last ride cannot be deleted |
| `SimulationServiceTest` | a day is stored and reopened, determinism, utilisation sanity |
| `CsvExporterTest` | one row per ride, quoting of names with commas |
| `RideDefinitionTest` | name/capacity/window boundaries before SQL is reached |
| `RideScheduleTest` | a ride only boards inside its window; utilisation uses open minutes |
| `TimeBucketTest` | hourly averages, labels and padding of the series |
| `HourlyMetricsTest` | the hourly slices add up to the daily totals |
| `RunFilterTest` | history filter by policy and free-text search |

### One defect found and fixed

`StatsCollector` divided two `int` values when it calculated seat utilisation, so
the result was truncated to zero before it was widened to `double`. Every ride
reported 0% seats filled while its passenger count was correct.
`SimulationServiceTest.aRideThatCarriedGuestsHasPositiveUtilisation` failed with
"Carousel carried 1751 guests but reported utilisation 0.0"; the fix is commit
`822ae0b`, and the test passes since.
