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
