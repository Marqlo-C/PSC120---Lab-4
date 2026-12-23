# KH Mate Choice Model

An agent-based simulation of why couples tend to match in attractiveness. It asks whether people have to *want* a similar partner, or whether matching appears even when everyone wants the most attractive one.

**It appears either way, but for different reasons.** When agents only chase attractiveness, partners' scores still end up correlated at **r = 0.61**, because the most attractive agents pair off first and leave the pool. Keep refilling the pool and that drops to **0.27**. When agents look for someone similar, r stays around **0.85** in both cases.

| Everyone wants the most attractive partner | Everyone wants a similar partner |
|---|---|
| ![Pair correlation climbs slowly from about 0 to 0.6 over 50 steps](graph%20images/no_replacement_non-spatial_ATTRACTIVE_Choosiness_3.png) | ![Pair correlation stays between 0.8 and 0.9 from the first step](graph%20images/no_replacement_non-spatial_SIMILAR_Choosiness_3.png) |
| Matching builds up as the pool empties | Matching is there from the first dates |

The model is based on Kalick and Hamilton, [The matching hypothesis reexamined](https://doi.org/10.1037/0022-3514.51.4.673) (1986), and was a lab for Agent-Based Modeling (PSC 120) at UC Davis. It is written in Java on the [MASON](https://cs.gmu.edu/~eclab/projects/mason/) simulation library.

## How it works

By default, 1,000 males and 1,000 females each get an attractiveness score from 1 to 10. Every step, each single agent goes on a date with someone of the other sex. If both say yes, they become a couple and leave the pool. Agents get less picky with every date.

What makes an agent likely to say yes depends on the rule:

| Rule | Prefers |
|---|---|
| `ATTRACTIVE` | the most attractive partner |
| `SIMILAR` | a partner close to their own score |
| `MIXED` | an even blend of the two |
| `MIXED2_FRUSTRATION` | attractive partners at first, then similar ones as dates fail |

## Results

Correlation between partners' scores, averaged over 20 runs per setting at the default choosiness of 3:

| Rule | Everyone pairs off once | Couples replaced by new agents | Can only date neighbors on a grid* |
|---|---|---|---|
| `ATTRACTIVE` | 0.61 | 0.27 | 0.42 |
| `SIMILAR` | 0.84 | 0.86 | 0.75 |
| `MIXED` | 0.73 | 0.73 | 0.60 |
| `MIXED2_FRUSTRATION` | 0.64 | 0.60 | 0.51 |

\* Without replacement.

- **Pickier agents match more closely** under every rule.
- **Dating only nearby agents weakens matching**, but the rules stay in the same order.
- **Agents that get frustrated sooner match more closely**, because frustration moves them toward partners like themselves.

The [lab notes](lab_notes.md) have the formulas, the full tables for all seven parts of the lab, and the model's limits.

## Run it

You need a JDK (tested with Java 25). The libraries are included.

**Reproduce the numbers.** This runs without a window and takes a few seconds:

```bash
experiments/run.sh 3 maxAttractiveness
```

The first argument is the number of runs per setting. The second is which experiment to run: `choosiness`, `maxAttractiveness`, `maxFrustration`, `space` or `population`. Each one writes a CSV to `experiments/out/`. The ones that use replacement take minutes, and `population` is the slowest. The 20-run results behind the tables are in [`experiments/results.csv`](experiments/results.csv).

**Watch it live.** In Eclipse, import these three folders as existing projects, then run `khModel.AgentsGUI`:

- `MASON.zip_expanded/MASON`
- `MASONplus9.1.zip_expanded/MASONplus9.1`
- `kh-models-charts.zip_expanded/kh-models-charts`

You can change the rule, choosiness, population and the other settings in the model tab before pressing play.

## What's where

| Path | Contents |
|---|---|
| [`kh-models-charts.zip_expanded/…/khModel`](kh-models-charts.zip_expanded/kh-models-charts/src/khModel) | The model. `Agent.java` holds the dating rules, `Environment.java` the settings, `Experimenter.java` the correlation |
| [`experiments`](experiments) | Batch runner and results |
| [`graph images`](graph%20images) | 64 charts saved from the live version. Five [do not match their file names](lab_notes.md#known-chart-problems) |
| `MASON.zip_expanded`, `MASONplus9.1.zip_expanded` | Libraries, not part of this project |

## Credits

- **Model:** PSC 120 class, UC Davis.
- **Experiments and analysis:** Marq Lott.
- **MASON:** Sean Luke and others at George Mason University, mostly under the [Academic Free License 3.0](MASON.zip_expanded/MASON/LICENSE).
- **MASONplus:** the sweep and charting layer used in the course.
