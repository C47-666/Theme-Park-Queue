# Theme Park Queue Simulation and Operations Decision-Support System

COMP603 / ENSE600 - Program Design & Construction - Assignment 1 (Project 1)
2026 CJLU

## What the system does

The simulator models one operating day at a theme park and lets an operations
planner compare queue-management policies. Visitors arrive across the day
according to a configurable arrival pattern and distribute themselves among the
park's rides. Each ride has a fixed capacity per departure, a boarding duration
and admission restrictions; its queue is served according to a swappable queue
policy - plain first-in-first-out, a FastPass-to-regular admission ratio, or
strict VIP priority. After a run the system reports per-ride average and maximum
waiting time, throughput and capacity utilisation, persists the result, and can
compare several saved runs side by side.

## Build and run

The project is a standard Maven project and needs **no manual configuration**.

```
mvn clean compile          # build
mvn exec:java              # run the console application
mvn test                   # run the JUnit 4 test suite
```

No global Maven installation is required - a Maven Wrapper (`./mvnw`) is
included, so `./mvnw clean compile` works on a machine that only has a JDK.

## Requirements

- JDK 17 or newer
- Nothing else (no database, no external library beyond JUnit for tests)

## Package structure

| Package | Responsibility |
| --- | --- |
| `com.cjlu.park` | `Main` - entry point only |
| `com.cjlu.park.domain` | The model: visitors, tickets, rides and the visitor lifecycle. Knows nothing about the console or storage. |
| `com.cjlu.park.policy` | The swappable rules: queue-selection policies, arrival strategies and admission rules. |
| `com.cjlu.park.engine` | Orchestration: the simulation clock, the seedable random source, the visitor factory and the engine that drives a run. |
| `com.cjlu.park.observe` | Observation: the statistics collector and the console reporter, both driven through `SimulationObserver`. |
| `com.cjlu.park.persist` | Durability: `RunRecord`, the `RunRepository` abstraction and its file-backed implementation. |
| `com.cjlu.park.ui` | The console user interface. |

## Design patterns applied

- **Strategy** - `QueuePolicy` and `ArrivalStrategy` make the selection and
  arrival rules replaceable without touching `Ride` or `SimulationEngine`.
- **State** - `VisitorState` models the visitor lifecycle so that illegal flag
  combinations cannot occur.
- **Observer** - `SimulationObserver` decouples measurement and reporting from
  the engine.
- **Composite** - `AllOfRule` is itself an `AdmissionRule`, so admission rules
  compose.
- **Factory** - `VisitorFactory` is the single place where visitors are built.
- **Singleton** - the file repository is created once and shared.
- **DAO / Repository** - `RunRepository` isolates the storage mechanism, so a
  different backend can be substituted without changing the engine.

## Extensibility

The interface set is the extension point. A different storage backend is a new
`RunRepository`; a new queue rule is a new `QueuePolicy`; a new admission rule
is a new `AdmissionRule`. None of them requires editing the engine.

## Status

The simulator runs end to end: a park day can be configured, advanced minute by
minute, run to completion, reported and saved, and any number of saved runs can
be compared side by side. `mvn clean test` builds the project and runs the
JUnit 4 suite; `mvn exec:java` starts the console interface.

### What the default scenario shows

The default park (four rides, about 22 seats per minute of total capacity) is
sensitive to the arrival rate in the way queueing theory predicts:

| guests/minute | arrivals | average wait | longest wait | guests who never rode |
| --- | --- | --- | --- | --- |
| 4 | 2418 | 0.03 min | 3 min | 19 |
| 6 | 3635 | 0.11 min | 4 min | 38 |
| 8 | 4797 | 10.68 min | 21 min | 218 |
| 10 | 5988 | 21.99 min | 36 min | 1266 |

Below the capacity of the park the queues drain as fast as they form; once
demand approaches capacity the waiting time grows sharply. 8 guests per minute
is the default because it sits in that interesting region, where the choice of
queue policy actually changes the outcome:

| policy (8 guests/min, uniform arrivals) | average wait | longest wait |
| --- | --- | --- |
| FIFO | 10.68 min | 21 min |
| FastPassRatio(3:1) | 8.62 min | 33 min |
| VipFirst | 8.65 min | 32 min |

That is the trade-off the tool exists to expose: giving priority to some guests
lowers the average wait but lengthens the worst case for everybody else.

### Modelling decisions, stated rather than hidden

- Boarding is instantaneous at a minute boundary; the dwell time then occupies
  whole minutes.
- Every guest arrives with a plan of 2 to 4 rides and leaves once the plan is
  complete. Without such a limit guests would ride indefinitely and the park
  would saturate for reasons that have nothing to do with the queue policy.
- A guest that runs out of patience abandons the visit rather than moving to
  another ride. This keeps the model free of hidden retry state and makes the
  abandonment rate a meaningful metric.
- A guest that balks at a long queue looks again on the next minute and leaves
  the park at closing time.
