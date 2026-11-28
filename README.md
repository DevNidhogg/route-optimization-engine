# Fleet Planner — Route Optimization Engine

A local workbench for the capacitated vehicle routing problem with time windows (CVRPTW). Build a planar delivery scenario, compare three optimization strategies, and inspect feasible routes and arrival times.

> Documentation staged. Source code, executable and captured solver media are not yet present in this repository.

## Run

The prepared distribution requires Java 17 or later. Once uploaded, double-click `run.bat`, run `sh run.sh`, or execute `java -jar dist/app.jar`. No external routing API, internet, map tiles or solver package is needed.

The seeded 28-customer demonstration starts automatically. Click the map to add a delivery point; right-click to move the depot. Edit or remove customers in the Customers tab. Fleet allows different vehicle capacities, speed, distance limits and return deadlines. Select **Solve / compare** to evaluate the three algorithms. The drop-down switches between results; the Routes tab lists visits, loads, distance and completion times. Enter a unit cost and press Enter to estimate the selected route cost. Export scenarios and route reports independently.

## Mathematical model

A route begins and ends at the single depot. Distances use Euclidean geometry, precomputed in a symmetric matrix. For customer j after customer i:

```
arrival[j] = max(ready[j], departure[i] + distance[i,j] / speed[v])
departure[j] = arrival[j] + service[j]
```

Every customer must satisfy its due time on arrival; the vehicle must satisfy capacity, maximum total distance and return deadline (including depot deadline). Waiting is allowed. Demand is nonnegative and unsplittable. A customer appears at most once. Infeasible customers are listed explicitly. Comparison prefers more served customers, then shorter distance. Cost is based on a user-entered linear rate, not traffic or fuel prediction.

## Search strategies

| Strategy | Search |
|---|---|
| Nearest neighbor | Greedy feasible append, then cheapest feasible insertion |
| 2-opt | Segment reversal within a route; retains feasible distance-reducing candidates |
| Simulated annealing | Seeded relocations within and between vehicles; feasible moves accepted by a cooling schedule; best state retained, followed by insertion and 2-opt |

Every emitted route is re-evaluated independently. These heuristics are not exact solvers. Unserved customers may reflect a poor heuristic allocation rather than true mathematical infeasibility. Fixed random seeds reproduce search decisions, not measured runtime.

## Reproducible demonstration

The built-in scenario uses 28 customers, three vehicles and a fixed random seed. Local test results:

| Algorithm | Distance | Unserved |
|---|---:|---:|
| Nearest neighbor | 532.26 | 0 |
| 2-opt | 502.02 | 0 |
| Simulated annealing | 470.12 | 0 |

Distances are geometric units. This is an instance-specific improvement, not a general optimality guarantee.

## Scenario format

UTF-8 records, one per line, headed by ROUTING-1:

```text
ROUTING-1
D,50,50,300
V,45,400,300,2
V,45,400,300,2
P,1,25,40,5,0,160,1
P,2,72,81,3,10,160,2
```

D: x, y, depot deadline. V: capacity, max distance, return deadline, speed. P: id, x, y, demand, ready, due, service. Coordinates are 0–1000. Units must be consistent. Import rejects malformed fields and duplicate IDs. Limits: 150 customers, 20 vehicles, 100 KB scenario file. All solvers run in a worker, with bounded search iterations and no continuous idle animation.

## Distribution layout

```
src/main/java/Routing.java    model, route evaluator, search, scenario codec
src/main/java/Main.java       map editor, tables, comparison and exports
src/main/java/Ui.java         local UI helpers
src/test/java/SmokeTest.java  feasibility, coverage, deterministic results
```

Regression checks cover route feasibility, no duplicate customers, complete served/unserved accounting, deterministic annealing, impossible demands and import/export round-trips. The prepared distribution contains a real local verification log. GitHub Actions has not been executed here. Native Windows execution has not been verified.

## Boundaries

This is a planar logistics simulator, not road navigation. It does not account for road networks, live traffic, turn restrictions, elevation, multiple depots, mandatory breaks, vehicle dimensions or dynamic orders. Real-world dispatch requires further validation and operational constraints.

Windows launch scripts honor JAVA_HOME and provide a startup log and diagnostic script. Java 21 on Linux was used for local regression runs; native Windows and Java 17 runtime execution remain unverified.
