# Fleet Planner — Route Optimization Engine

A local workbench for the capacitated vehicle routing problem with time windows (CVRPTW). Build a planar delivery scenario, compare three optimization strategies, and inspect feasible routes and arrival times.

![Actual route comparison across three solver strategies](docs/media/demo.gif)

[Optimized route](docs/media/screenshot.png) · [Nearest neighbor](docs/media/nearest-neighbor.png) · [2-opt](docs/media/two-opt.png) · [Verification log](docs/verification.txt)

## Run

Install Java 17 or later. Double-click `run.bat`, run `sh run.sh`, or execute `java -jar dist/app.jar`. No external routing API, internet, map tiles or solver package is needed.

The seeded 28-customer demonstration starts automatically. Click the map to add a delivery point; right-click to move the depot. Edit or remove customers in the Customers tab. Fleet allows different vehicle capacities, speed, distance limits and return deadlines. Select **Solve / compare** to evaluate the three algorithms. The drop-down switches between results; the Routes tab lists visits, loads, distance and completion times. Enter a unit cost and press Enter to estimate the selected route cost. Export scenarios and route reports independently.

## Mathematical model

A route begins and ends at the single depot. Distances use Euclidean geometry, precomputed in a symmetric matrix. For customer j after customer i:

```
arrival[j] = max(ready[j], departure[i] + distance[i,j] / speed[v])
departure[j] = arrival[j] + service[j]
```

Every customer must satisfy its due time on arrival; the vehicle must satisfy capacity, maximum total distance and return deadline (including depot deadline). Waiting is allowed. All demand is nonnegative and unsplittable. A customer appears at most once. Infeasible customers are listed explicitly, not silently forced into a route. The comparison prefers more served customers, then shorter total distance. Cost is an estimate based on a user-entered linear rate, not a traffic or fuel prediction.

### Solvers

| Strategy | Search |
|---|---|
| Nearest neighbor | Greedy feasible append, then cheapest feasible insertion of remaining customers |
| 2-opt | Reverses a segment within a vehicle route; retains only feasible distance-reducing candidates, with bounded passes |
| Simulated annealing | Seeded relocations within and between vehicles; feasible moves accepted by a cooling schedule; best encountered state retained, followed by insertion and 2-opt |

Every emitted route is re-evaluated independently. These heuristics are not an exact optimization solver; unserved customers may reflect a poor heuristic allocation rather than true mathematical infeasibility. Fixed random seeds reproduce the same search decisions, not the measured runtime.

## Reproducible demonstration

The built-in scenario uses 28 customers, 3 vehicles and a fixed random seed. Local test results:

| Algorithm | Distance | Unserved |
|---|---:|---:|
| Nearest neighbor | 532.26 | 0 |
| 2-opt | 502.02 | 0 |
| Simulated annealing | 470.12 | 0 |

The route distances are geometric units. The example demonstrates improvement on this instance only; no guarantee applies to arbitrary scenarios.

## Scenario format

UTF-8 CSV-like records, one per line, headed by `ROUTING-1`:

```text
ROUTING-1
D,50,50,300
V,45,400,300,2
V,45,400,300,2
P,1,25,40,5,0,160,1
P,2,72,81,3,10,160,2
```

`D,x,y,depotDeadline`; `V,capacity,maxDistance,returnDeadline,speed`; `P,id,x,y,demand,ready,due,service`. Coordinates are 0–1000. Units must be consistent across distance, speed, time and cost. Import rejects malformed fields and duplicate IDs. Limits: 150 customers, 20 vehicles, 100 KB scenario file. All solvers run in a worker, with bounded search iterations and no continuous animation while idle.

## Source layout and verification

```
src/main/java/Routing.java  model, route evaluator, search, scenario codec
src/main/java/Main.java     map editor, tables, comparison and exports
src/main/java/Ui.java       local UI helpers
src/test/java/SmokeTest.java feasibility, coverage, deterministic results
```

Run `sh test.sh` or `test.bat` to rebuild and verify. Regression checks cover route feasibility, no duplicate customers, complete served/unserved accounting, deterministic annealing, impossible demands and import/export round-trips. `docs/verification.txt` contains a real local result. GitHub Actions is configured for Linux and Windows but has not been executed here. Native Windows execution has not been verified locally.

The GIF is a sequence of actual solver UI states. Capture one with `java -jar dist/app.jar --preview docs/media/screenshot.png 2` (algorithm index 0, 1 or 2).

## Boundaries

This is a planar logistics simulator, not road navigation. It does not account for road networks, live traffic, turn restrictions, elevation, multiple depots, mandatory breaks, vehicle dimensions or dynamic orders. Real-world dispatch requires further validation and operational constraints.

## Launch diagnostics

The included JAR targets Java 17 bytecode and is intended to run on Java 17 or newer. Windows `run.bat` honors `JAVA_HOME` when it points to a Java installation and writes `last-run.log`. If startup fails, run `diagnostico.bat` to capture the Java version and error in `diagnostico.txt`. Java 21 on Linux was used for the local regression runs; native Windows and Java 17 runtime execution remain unverified.
