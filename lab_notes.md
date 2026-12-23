# Lab notes: KH mate-choice model

PSC 120, Lab 4. These notes cover all seven parts of the lab. Numbers are averages over 20 runs with different random seeds. All of them come from [`experiments/results.csv`](experiments/results.csv), except the average attractiveness of early and late couples in Parts 1 and 2, which came from a separate set of 20 runs. See [the README](README.md) for what the project is and how to run it.

## The question

Couples tend to be similar in attractiveness. That could be because people look for someone like themselves, or because everyone wants the most attractive partner and settles for who is left. The model tests whether the second explanation is enough.

## How the model works

- Each agent has a sex and a whole-number attractiveness score from 1 to `maxAttractiveness`.
- Each step, every unpaired agent goes on one date with a random member of the other sex. In the spatial version, the date must be within `dateSearchRadius` cells.
- Each agent works out a probability of saying yes. The couple forms only if both say yes, and then leaves the pool.
- With `replacement` on, two new agents with random scores take the couple's place.

The base probability depends on the rule. `A` is the partner's score, `D` is the difference between the two scores, `M` is `maxAttractiveness` and `c` is `choosiness`.

| Rule | Probability of saying yes |
|---|---|
| `ATTRACTIVE` | `(A / M)^c` |
| `SIMILAR` | `((M − D) / M)^c` |
| `MIXED` | average of the two |
| `MIXED2_FRUSTRATION` | starts as `ATTRACTIVE` and shifts to `SIMILAR` as dates fail |

Agents also get less picky with every date. The base probability is raised to the power `(maxDates − dates) / maxDates`, so it reaches 1 after 50 dates at the default setting.

## What is measured

**r** is the correlation between the two partners' scores across all couples formed so far. 0 means random pairing and 1 means perfect matching. This is the line in every chart in [`graph images`](graph%20images). The charts do not show how many agents have paired.

Defaults unless a table says otherwise: 1,000 males and 1,000 females, choosiness 3, `maxAttractiveness` 10, `maxDates` 50, `maxFrustration` 50, non-spatial, no replacement. Runs stop when everyone has paired, or at step 1,000.

## Parts 1 and 2: rule, choosiness and replacement

Final r:

| Rule | Replacement | c = 1 | c = 2 | c = 3 |
|---|---|---|---|---|
| `ATTRACTIVE` | no | 0.31 | 0.51 | 0.61 |
| `ATTRACTIVE` | yes | 0.05 | 0.18 | 0.27 |
| `SIMILAR` | no | 0.57 | 0.76 | 0.84 |
| `SIMILAR` | yes | 0.58 | 0.78 | 0.86 |
| `MIXED` | no | 0.40 | 0.62 | 0.73 |
| `MIXED` | yes | 0.38 | 0.61 | 0.73 |
| `MIXED2_FRUSTRATION` | no | 0.32 | 0.53 | 0.64 |
| `MIXED2_FRUSTRATION` | yes | 0.17 | 0.45 | 0.60 |

- **More choosiness means closer matching** under every rule.
- **Wanting an attractive partner is enough to produce matching.** `ATTRACTIVE` agents ignore their own score, yet they reach r = 0.61.
- **That matching comes from the pool running down.** When half of the `ATTRACTIVE` couples have formed, r is only 0.14. Couples formed in steps 1–10 average 7.8 in attractiveness, and those formed in steps 41–50 average 2.1. High scorers leave first, so later couples are matched because only low scorers remain.
- **Replacement is the test of that.** Refilling the pool cuts `ATTRACTIVE` from 0.61 to 0.27. `SIMILAR` barely moves, because its matching happens on each date.
- **`ATTRACTIVE` is slow.** It takes about 17 steps to pair half the population at choosiness 3, against 3 steps for `SIMILAR`.

## Part 3: frustration

`MIXED2_FRUSTRATION`, choosiness 3, with replacement. A lower `maxFrustration` means a faster switch from `ATTRACTIVE` to `SIMILAR`.

| `maxFrustration` | r, non-spatial | r, spatial |
|---|---|---|
| 10 | 0.74 | 0.69 |
| 30 | 0.65 | 0.60 |
| 50 | 0.60 | 0.54 |
| 100 | 0.53 | 0.47 |

Agents that get frustrated sooner end up better matched, because frustration moves them toward partners like themselves.

Frustration and dates go up together, by one per date. With both limits at 50, frustration is the date count under another name.

## Part 4: attractiveness scale

Final r at choosiness 3:

| Rule | M = 5 | M = 10 | M = 100 |
|---|---|---|---|
| `ATTRACTIVE` | 0.60 | 0.61 | 0.62 |
| `SIMILAR` | 0.85 | 0.84 | 0.83 |
| `MIXED` | 0.74 | 0.73 | 0.74 |
| `MIXED2_FRUSTRATION` | 0.64 | 0.64 | 0.66 |

The scale hardly matters. Both probability formulas divide by `M`, so only the spacing between scores changes. Everyone pairs at every scale.

## Parts 5 and 6: space

Final r at choosiness 3, with dates limited to neighboring cells (radius 1) on a 100 × 100 grid:

| Rule | Replacement | Non-spatial | Spatial |
|---|---|---|---|
| `ATTRACTIVE` | no | 0.61 | 0.42 |
| `SIMILAR` | no | 0.84 | 0.75 |
| `MIXED` | no | 0.73 | 0.60 |
| `MIXED2_FRUSTRATION` | no | 0.64 | 0.51 |
| `ATTRACTIVE` | yes | 0.27 | 0.24 |
| `SIMILAR` | yes | 0.86 | 0.82 |
| `MIXED` | yes | 0.73 | 0.68 |
| `MIXED2_FRUSTRATION` | yes | 0.60 | 0.54 |

Local dating weakens matching under every rule, but the order of the rules stays the same. It is also slower: without replacement, about 2% of agents are still single after 1,000 steps, while every non-spatial run finished by step 51.

## Part 7: population size and search radius

`MIXED`, choosiness 3, spatial, with replacement:

| Population | r, radius 1 | r, radius 20 |
|---|---|---|
| 200 | 0.53 | 0.72 |
| 2,000 | 0.68 | 0.73 |
| 8,000 | 0.71 | 0.73 |

What matters is how many possible partners are in reach. With 200 agents and a radius of 1, dates are rare and matching is weakest. A wide radius removes almost all of the population effect.

## Known chart problems

Five of the 64 saved charts do not match what the model produces at the settings in their file names:

| Chart | Problem |
|---|---|
| `PART7_…_Population_2000_DateSearchRadius_1` | Blank |
| `PART7_…_Population_2000_DateSearchRadius_20` | Ends near 0.12 in large jumps, as if few couples formed. Expected about 0.73 |
| `PART7_…_Population_8000_DateSearchRadius_20` | Changes only a few times and ends near −0.05. Expected about 0.73 |
| `with_replacement_non-spatial_SIMILAR_Choosiness_2` | Ends at 0.61, which is the `MIXED` result. Expected 0.78 |
| `no_replacement_non-spatial_Choosiness_3_SIMILAR_MaxAttractiveness_5` | Runs for 1,000 steps, but non-spatial runs end by about step 51. It looks like a spatial run |

## Limits

- Attractiveness is one fixed number that everyone agrees on. Agents do not learn or break up.
- In spatial runs, two agents in the same cell cannot date, because the neighbor search leaves out an agent's own cell.
- r is cumulative, so with replacement on it still includes the early steps before the model settles.
- These results describe the model. They were not compared with data on real couples.
