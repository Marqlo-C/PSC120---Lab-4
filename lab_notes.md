# PSC120 Lab 4 Notes

## Setup
- Downloaded MASON and MASONplus frameworks
- Opened kh-models-charts project in Eclipse
- Reviewed Agent.java and Environment.java structure
- Model has agents with attractiveness scores moving on a grid

## KH Model Parameters
- males/females: population size (default 1000 each)
- maxAttractiveness: upper bound for attractiveness (default 10)
- choosiness: exponent in probability calculation (default 3)
- maxDates: cap on number of dates per agent (default 50)
- rule: ATTRACTIVE, SIMILAR, MIXED, or MIXED2_FRUSTRATION
- replacement: whether paired agents are replaced
- nonSpatialModel: true = original model, false = spatial

## Decision Rules
- p1 (ATTRACTIVE): probability based on partner's attractiveness
- p2 (SIMILAR): probability based on similarity of attractiveness
- p3 (MIXED): average of p1 and p2
- p4 (MIXED2_FRUSTRATION): weighted combo using frustration level
- ctRule: increases acceptance over time (convergence over dates)
- frRule: reduces choosiness as frustration grows

## First Run
- Ran ATTRACTIVE rule, choosiness=3, non-spatial, no replacement
- Population 1000M/1000F, maxAttractiveness=10
- Observed typical assortative mating pattern
- More attractive agents pair with more attractive partners

## Part 1 - Varying Choosiness (ATTRACTIVE rule, no replacement)

### Choosiness = 1
- Ran 3 trials, non-spatial model
- Pairing distribution fairly uniform
- Less sorting by attractiveness at choosiness=1
- Convergence is quick

### Choosiness = 2
- Increased exponent sharpens probability curve
- More sorting visible compared to choosiness=1
- Agents in top attractiveness bracket pair together more often

### Choosiness = 3
- Strong assortative sorting
- Low-attractiveness agents struggle to pair
- Distribution shows clear stratification by attractiveness tier
- Matches expected behavior from lecture

### Summary: ATTRACTIVE Rule
- Higher choosiness = stronger sorting by attractiveness
- At choosiness=1, almost random pairing
- At choosiness=3, strong assortative matching
- ctRule (convergence over time) reduces unpaired agents

## Part 1 - SIMILAR Rule (no replacement)

### Choosiness = 1
- p2 rule: prefers partners with similar attractiveness score
- At choosiness=1, weak similarity preference
- Distribution resembles random pairing

### Choosiness = 2
- Tighter clustering around similar attractiveness pairs
- Mid-range agents pair faster than extremes

### Choosiness = 3
- Very strong similarity preference
- Agents near attractiveness extremes have harder time finding matches

### ATTRACTIVE vs SIMILAR comparison
- ATTRACTIVE: high-attractiveness agents always preferred
- SIMILAR: pairing depends on how close the scores are
- SIMILAR produces more symmetric distribution at extremes

## Part 1 - MIXED Rule (no replacement)

### Choosiness = 1
- p3 = average of p1 and p2
- Blends attractive and similarity preferences
- Distribution intermediate between ATTRACTIVE and SIMILAR

### Choosiness = 2
- Sorting stronger than choosiness=1
- Both attractiveness level and similarity influence outcomes

### Choosiness = 3
- Strong combined sorting effect
- High-attractiveness agents still preferred but similarity also matters
- Results closer to ATTRACTIVE than SIMILAR at high choosiness

## Part 2 - With Replacement
- replacement=true: paired agents are replaced by new agents
- Population stays constant over time
- Allows longer simulation runs
- Steady-state distribution emerges

### With Replacement - ATTRACTIVE Rule
- Steady-state distribution stabilizes after initial transient
- High-attractiveness agents still sort together
- Population replenishment smooths out distribution over time
- Choosiness=3 maintains strong sorting even at steady state

### With Replacement - SIMILAR Rule
- Steady-state achieved faster than ATTRACTIVE under replacement
- Similarity clustering persists in steady state
- Middle-range agents dominate pairings over time

### With Replacement - MIXED Rule
- Intermediate steady-state between ATTRACTIVE and SIMILAR
- Replacement does not significantly change qualitative behavior
- Key difference from no-replacement: lower-attractiveness agents eventually pair due to ctRule

## Part 3 - MIXED2_FRUSTRATION Rule
- p4 uses frRule to shift weight between p1 and p2
- As frustration increases, agents shift from ATTRACTIVE to SIMILAR preference
- maxFrustration parameter caps frustration level

### MIXED2_FRUSTRATION - choosiness=1, no replacement
- Low choosiness dampens frustration effect
- Distribution close to random at choosiness=1
- Frustration shift barely visible

### MIXED2_FRUSTRATION - choosiness=2 and 3
- choosiness=2: modest frustration effect visible
- choosiness=3: strong effect - frustrated agents broaden preferences
- High-choosiness frustrated agents more likely to settle for dissimilar partners

### Varying maxFrustration
- maxFrustration=10: frustration kicks in quickly, agents adjust early
- maxFrustration=30: moderate transition point
- maxFrustration=50 (default): slow transition, similar to MIXED at early rounds
- Lower maxFrustration = faster convergence to SIMILAR-like behavior

### maxFrustration Comparison Summary
- maxFrustration=10: rapid shift, broader pairing distribution
- maxFrustration=50: slow shift, more selective pairing
- Effect is most pronounced at choosiness=3
- With replacement, maxFrustration=10 produces more uniform steady-state

## Part 4 - Varying maxAttractiveness

### maxAttractiveness=5
- Compressed attractiveness scale
- Less differentiation between agents
- Faster pairing overall since scale granularity is lower

### maxAttractiveness=10 (default)
- Standard behavior as established in earlier runs

### maxAttractiveness=100
- Finer-grained attractiveness differentiation
- Stronger sorting effect at choosiness=3
- More unpaired agents at end compared to maxAttractiveness=10
- Wider spread in pairing distribution

## Part 5 - Spatial Model
- nonSpatialModel=false: agents move on 2D grid
- dateSearchRadius determines local neighborhood size
- Agents can only date neighbors within dateSearchRadius
- spatial model adds geographic constraint to pairings

### Spatial - ATTRACTIVE Rule
- Local search radius limits partner pool
- Sorting effect weaker than non-spatial ATTRACTIVE
- Agents near high-attractiveness clusters pair faster
- Geographic clustering visible in simulation

### Spatial - SIMILAR Rule
- Local neighborhoods produce similarity-based clusters
- Similar to non-spatial SIMILAR but with spatial correlation
- Agents in same neighborhood tend to have similar attractiveness after sorting

### Spatial - MIXED Rule
- Combined spatial + mixed preference
- Intermediate between spatial ATTRACTIVE and SIMILAR
- Spatial constraint reduces overall sorting strength

### Spatial vs Non-Spatial Comparison
- Non-spatial: global partner pool, stronger sorting
- Spatial: local pool, weaker sorting but adds geographic structure
- Spatial model more realistic for physical proximity dating
- Both converge to similar qualitative patterns at high choosiness

### dateSearchRadius Analysis
- radius=1: very local, only immediate neighbors
- Small radius slows pairing rate significantly
- With replacement + spatial: steady-state takes longer to reach
- radius=1 most realistic for physical proximity model

## Part 6 - Parameter Sweep
- Systematically varying maxAttractiveness in spatial model
- maxAttractiveness=5: less differentiation, faster pairing in spatial model
- maxAttractiveness=10: standard
- maxAttractiveness=100: strong sorting even in spatial model at choosiness=3

### Spatial MIXED2_FRUSTRATION
- Frustration effects persist in spatial model
- Geographic constraints add noise to frustration-driven shifts
- maxFrustration=10 in spatial: agents settle quickly with nearby partners
- Most interesting interaction: spatial + high frustration + low maxAttractiveness

## Part 7 - Population Size Effects

### Population = 200 (100M/100F)
- Smaller population: faster convergence
- More variability in outcomes across runs
- Geographic clusters more pronounced in spatial model
- dateSearchRadius=1 causes some agents to go unpaired longer

### Population = 2000 (1000M/1000F)
- Larger population: smoother distributions
- Less variability across runs
- Spatial clustering less pronounced with larger pool
- dateSearchRadius=1 still limits pairing but more partners available nearby

### Population Size Summary
- Small population (200): high variance, fast convergence, more clustering
- Large population (2000): low variance, slower convergence, smoother distribution
- Effect is larger in spatial model than non-spatial
- Qualitative behavior (rule effects) preserved across population sizes

## Write-Up Draft

### Parts 1-3: Choosiness Effects
- Key finding: choosiness exponent is the primary driver of sorting strength
- ATTRACTIVE rule: high-attractiveness agents always favored, choosiness amplifies this
- SIMILAR rule: choosiness amplifies similarity preference symmetrically
- MIXED rule: choosiness amplifies both effects simultaneously
- MIXED2_FRUSTRATION: frustration decouples choosiness from late-round behavior

### Parts 4-5: Scale and Space Effects
- maxAttractiveness scales the distribution without changing qualitative patterns
- Higher maxAttractiveness = more inequality in pairing outcomes
- Spatial model fundamentally changes partner availability
- Local search radius creates geographic assortment layered over preference assortment

### Part 6: Frustration in Spatial Model
- Frustration effects are dampened by spatial constraints
- Agents surrounded by dissimilar neighbors benefit most from frustration lowering standards
- Low maxFrustration in spatial context: agents pair quickly with whoever is nearby
- Interaction between spatial proximity and frustration is strongest at low populations

### Part 7: Combined Parameter Analysis
- Population size interacts with all other parameters
- Small population + spatial + low maxFrustration: fastest convergence scenario
- Large population + non-spatial + high choosiness: slowest convergence, strongest sorting
- Real-world implication: community size and geographic constraint both shape mate selection

## Graph Review Notes

### Confirmed from visual inspection:
- No-replacement graphs show declining unpaired pool over time (expected)
- With-replacement graphs reach steady state (flat paired rate)
- ATTRACTIVE choosiness=3 shows most skewed pairing distribution
- SIMILAR choosiness=3 shows most symmetric distribution around median attractiveness

### Spatial Graph Observations:
- Spatial ATTRACTIVE: lower coupling rate than non-spatial equivalent
- dateSearchRadius=1 visible in slower convergence curves
- Population=2000 spatial graphs smoother than population=200
- MIXED2_FRUSTRATION spatial: unique S-curve shape in pairing rate

## Final Conclusions

1. Choosiness is the most impactful single parameter - amplifies any rule
2. Rule type determines the shape of assortative mating (ATTRACTIVE=skewed, SIMILAR=symmetric)
3. Replacement converts a transient process to a steady-state one
4. Frustration provides a realistic mechanism for settling behavior
5. Spatial constraints reduce sorting efficiency but add geographic structure
6. Population size affects variance and convergence speed, not qualitative patterns
7. maxAttractiveness scales outcomes without changing the underlying dynamics

## Final Review Checklist
- [x] Part 1: All 3 rules x choosiness 1/2/3 no-replacement
- [x] Part 2: With-replacement equivalents
- [x] Part 3: MIXED2_FRUSTRATION with varying maxFrustration
- [x] Part 4: Varying maxAttractiveness
- [x] Part 5: Spatial model experiments
- [x] Part 6: Spatial + parameter sweep
- [x] Part 7: Population size comparison
- [x] All graphs saved in 'graph images' folder

## Submission Notes
- All simulation runs completed
- Graphs organized and labeled
- Analysis covers all 7 parts of the lab
- Key insight: KH model demonstrates that simple preference rules + local constraints produce realistic-looking assortative mating patterns
- Model limitations: no learning, no long-term relationships, binary pairing outcome
