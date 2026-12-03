# Convex Hull Algorithms: Sweep vs. Marriage-Before-Conquest

Java implementation and benchmark of two 2D convex hull algorithms: an O(n log n) sweep and the output-sensitive O(n log h) marriage-before-conquest algorithm, built on a linear-time median and a randomized linear-programming step.

![Convex hulls of the four dataset families](docs/figures/datasets-hulls.png)

## Context

- **Course:** INF421 *Design and Analysis of Algorithms*, École Polytechnique (2nd year, autumn 2022; report submitted January 2023)
- **Assignment:** "Convex hulls", designed by Marc Glisse (Inria)
- **Team:** Marco Paina and Jonas Wehrung-Montpezat. The code and the report are joint work.

## What it does

Given a set of points in the plane, the program computes the vertices of their convex hull. It does this in two ways and compares them:

1. **Sweep** (monotone chain): sort the points by x, build the upper hull with a stack and an orientation test, then do the same for the lower hull.
2. **Marriage-before-conquest (MBC)**: find the median x-coordinate, then find the hull edge ("bridge") that crosses it. Recurse only on the points to the left of the bridge's left end and to the right of its right end; every point under the bridge is discarded. The running time depends on the hull size h as well as on n.

Both algorithms are run on randomly generated datasets:

| Dataset | Class | Points | Expected hull size |
|---|---|---|---|
| A | `SquareDataset` | uniform in the unit square, plus its 4 corners, randomly rotated and shuffled | 4 |
| B | `UniformSquareDataset` | uniform in the unit square | O(log n) |
| C | `DiskDataset` | uniform in the unit disk (rejection sampling) | O(n^(1/3)) |
| D | `CircleDataset` | uniform on the unit circle | n |
| E | `TriangleDataset` | like A, with a triangle instead of a square | 3 |

## Technical highlights

- **Output-sensitive divide and conquer.** MBC drops every point under each bridge before recursing, which gives an O(n log h) bound instead of O(n log n). On dataset A the number of recursive calls stays constant (`MBC.count`).
- **Linear-time median without sorting.** `Median.quickMedian` is a quickselect that partitions in place over a slice view of the list (`MedianInstance`), so no sublists are copied. A median-of-medians pivot was also implemented (`Median.medianOfMedians`), but its constant factor made it slower than sorting in practice. A cheap pivot on shuffled data won.
- **A median that splits the points cleanly.** MBC uses the midpoint of the two middle elements as the separating x-coordinate, so the split never falls on an input point.
- **Randomized linear programming for the bridge.** `MBC.basisPoints` shuffles the points and inserts them one by one, keeping the lowest line that passes above all points seen so far at x = x_m. The expensive O(k) search for a new pair of supporting points only runs when the inserted point lies above the current line. With a random insertion order, that happens with probability O(1/k), so the expected cost is linear.
- **Symmetry instead of duplicated code.** The lower hull is the upper hull of the point set mirrored through the origin, (x, y) → (−x, −y). Both algorithms reuse their upper-hull routine for it.
- **Measuring the implementation, not the language.** A first Python version was abandoned because Python's built-in sort runs in C and beat the team's own pure-Python linear-time median. The Java rewrite makes the comparison meaningful. Timings are averaged over many random datasets (`ComplexityPlot`, `Experiments`).

![MBC step by step](docs/figures/mbc-steps.png)

## Getting started

Requirements: JDK 17+ and Maven 3. Tested with JDK 25 and Maven 3.9.9. The plotting scripts need Python 3 with matplotlib.

```bash
# Build
mvn compile

# Demo: dataset A with 100 points. Opens a window with the sweep hull,
# then, 2 s later, a second window with the MBC hull.
mvn exec:java

# Same demo for another dataset
mvn exec:java -Dexec.mainClass=convexhull.CircleDataset   # or UniformSquareDataset, DiskDataset, TriangleDataset

# Benchmarks (console output)
mvn exec:java -Dexec.mainClass=convexhull.Median   # quickselect vs. sort, 100k points
mvn exec:java -Dexec.mainClass=convexhull.MBC      # sweep vs. MBC on one 10M-point dataset A (~1 GB of memory)

# Regenerate the timing curves in results/ (overwrites the committed data; takes a while)
mvn exec:java -Dexec.mainClass=convexhull.ComplexityPlot
```

Plots are drawn from the text files in `results/`:

```bash
python3 scripts/quad_plot.py          # sweep vs. MBC, one panel per dataset
python3 scripts/plot_hull_size.py     # hull size vs. n
python3 scripts/plot_sort_median.py   # quickselect vs. sort
python3 scripts/plot_sweep_sort.py    # sorting share of the sweep's running time
```

## Results

All results below come from the project report ([docs/report.pdf](docs/report.pdf)).

**Hull size.** It is constant on A, grows slowly on B (≈ log n) and C (≈ n^(1/3)), and equals n on D. So MBC can only beat the sweep on A-like inputs.

![Hull size vs. dataset size](docs/figures/hull-sizes.png)

**The sweep's cost is mostly sorting.** In Java, sorting takes about 70% of the sweep's running time (versus 6% in the earlier Python version). Quickselect beats sorting by a clear margin, which is what makes MBC competitive.

![Median vs. sort](docs/figures/median-vs-sort.png)

**Sweep vs. MBC.**
- On dataset A, MBC matches the sweep.
- On B, C and D, the sweep is clearly faster: MBC's larger constant isn't offset by a small h.
- On the largest test (40 million points, near the Java heap limit), the sweep took 34 s and MBC 41 s.

![Sweep vs. MBC on datasets A-D](docs/figures/sweep-vs-mbc.png)

## Known limitations

- **Plain floating-point orientation test.** The orientation predicate uses ordinary `double` arithmetic, and the assignment allows assuming that no three points are collinear. On dataset D with 10,000 or more points, nearly collinear neighbors on the circle can make the sweep drop a few hull vertices (about 0.7% at n = 100,000). There, its output differs from MBC's. On datasets A, B, C and E, the two algorithms returned identical hulls in all tested runs.
- **Student code, kept close to the original.** For publication, the code only received a package, descriptive class names, a Maven build and updated output paths. Otherwise it is the original course code, commented-out timing instrumentation included.

## Repository structure

```
.
├── pom.xml                      Maven build (JFreeChart for the scatter plots)
├── src/main/java/convexhull/
│   ├── Point.java               2D point, ordered by x
│   ├── Dataset.java             point set + orientation test; runs both algorithms
│   ├── SquareDataset.java …     dataset generators A–E (each has a demo main)
│   ├── Sweep.java               sweep / monotone chain
│   ├── MBC.java                 marriage-before-conquest + LP bridge finding
│   ├── Median.java              quickselect, median of medians
│   ├── Scatter.java             JFreeChart window showing points and hulls
│   ├── ComplexityPlot.java      timing sweeps written to results/
│   ├── Experiments.java         other timing experiments
│   └── Timer.java               nanosecond timer
├── scripts/                     matplotlib plotting scripts
├── results/                     benchmark outputs (n:value per line)
└── docs/
    ├── report.pdf               project report
    └── figures/                 figures from the report
```
