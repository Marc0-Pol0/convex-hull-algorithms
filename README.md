# Convex Hull Algorithms: Sweep vs. Marriage-Before-Conquest

Two 2D convex hull algorithms, implemented from scratch in Java and benchmarked against each other:
- the O(n log n) sweep;
- the output-sensitive O(n log h) marriage-before-conquest (MBC) algorithm, where h is the number of hull vertices.

![Convex hulls of the four dataset families](docs/figures/datasets-hulls.png)

**Context.**
- Course: INF421 *Design and Analysis of Algorithms*, École Polytechnique, winter 2023.
- Team project by Marco Paina and Jonas Wehrung-Montpezat.
- The assignment was written by Marc Glisse (Inria) and came with no starter code. Everything except Java's sort, its random number generator and the JFreeChart plotting library is our own.

## How it works

- **Sweep:** sort the points by x, then build the upper and lower hulls with a stack and an orientation test.
- **MBC:** split the points at the median x and find the hull edge (the "bridge") that crosses the split. Discard every point under the bridge, then recurse on each side. The cost depends on the hull size h, not only on n.

![MBC step by step](docs/figures/mbc-steps.png)

Implementation details:
- **Linear-time median.** An in-place quickselect. We also implemented median-of-medians, but it was slower in practice, so we kept quickselect. MBC needs a second median, which reuses the partitioning from the first one and costs about 4× less.
- **Bridge finding by randomized linear programming.** Points are inserted in random order. The current best edge is only recomputed when a new point lies above it, which gives expected linear time.
- **Lower hull for free.** Mirror the points through the origin and reuse the upper-hull code.
- **Profiling.** We timed each phase of MBC on 10 million points: 3.8 s finding bridges, 3.5 s computing medians and 0.8 s splitting.

The random datasets cover the whole range of hull sizes:

| Dataset | Points | Hull size |
|---|---|---|
| A (`SquareDataset`) | square + its 4 corners, randomly rotated | 4 |
| B (`UniformSquareDataset`) | uniform in a square | ~log n |
| C (`DiskDataset`) | uniform in a disk | ~n^(1/3) |
| D (`CircleDataset`) | on a circle | n |
| E (`TriangleDataset`) | triangle + its 3 corners | 3 |

## Results

These results come from the [project report](docs/report.pdf). The measured hull sizes match theory.

![Hull size vs. dataset size](docs/figures/hull-sizes.png)

Sorting takes about 70% of the sweep's running time (left). Our quickselect is almost 4× faster than sorting on 20,000 points (right). This is what lets MBC compete with the sweep without sorting at all.

<p>
  <img src="docs/figures/sort-vs-sweep.png" width="49%" alt="Sorting vs. full sweep">
  <img src="docs/figures/median-vs-sort.png" width="49%" alt="Quickselect vs. sorting">
</p>

On dataset A, where the hull size is bounded, MBC matches the sweep. It also scales to 40 million points: 34 s for the sweep, 41 s for MBC. On B, C and D, the hull grows with n, and the sweep is faster, as the analysis predicts.

![Sweep vs. MBC on datasets A–D](docs/figures/sweep-vs-mbc.png)

**Validation.**
- Both hulls are drawn over the same points, so we can check them visually.
- The quickselect is tested against a median computed by sorting.
- We re-ran the code before publishing: both algorithms returned identical hulls in 700 random runs on datasets A, B, C and E (5 to 100,000 points).
- On dataset D (every point is on the hull), from about 1,000 points the sweep occasionally misses a hull vertex (about 0.7% of them at 100,000 points). Neighboring points on the circle are nearly collinear, and our orientation test uses plain floating-point arithmetic. The assignment explicitly allowed this: it warns that "a numerical imprecision may let your program think that a point is slightly above a line while it is slightly below", and lets us "assume [...] that 3 points cannot be aligned".

## Getting started

Requirements: JDK 17+ and Maven. The plotting scripts need Python 3 with matplotlib.

```bash
mvn compile
mvn exec:java                                        # demo on dataset A: shows the sweep hull, then both hulls
mvn exec:java -Dexec.mainClass=convexhull.DiskDataset # same demo on another dataset
mvn exec:java -Dexec.mainClass=convexhull.Median      # benchmark: quickselect vs. sort
mvn exec:java -Dexec.mainClass=convexhull.MBC         # benchmark: sweep vs. MBC on 10M points (~1 GB of memory)

python3 scripts/quad_plot.py                          # sweep vs. MBC plots, from results/
```

`convexhull.ComplexityPlot` regenerates the timing data in `results/`. The other scripts in `scripts/` plot hull sizes and sort/median timings.

## Repository structure

```
src/main/java/convexhull/   algorithms (Sweep, MBC, Median), datasets A–E, benchmarks, JFreeChart viewer
scripts/                    matplotlib plotting scripts
results/                    benchmark data (n:value per line)
docs/                       report.pdf and figures
```
