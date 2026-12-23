package khModel;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import spaces.Spaces;

/**
 * Runs the KH mate-choice model without a window, many times per setting, and
 * writes one CSV row per run. The model classes are used unchanged: this file
 * only replaces the parts that draw (agent colors and live charts).
 *
 * Usage: java khModel.BatchRunner results.csv [runsPerSetting] [part]
 * Parts: choosiness, maxAttractiveness, maxFrustration, space, population
 */
public class BatchRunner {

	/** The model, minus the calls that color agents in the GUI. */
	static class HeadlessEnvironment extends Environment {
		HeadlessEnvironment(long seed) {
			super(seed, null);
			graphics = false;
		}

		public void makeAgents() {
			for (int i = 0; i < females; i++) add(true);
			for (int i = 0; i < males; i++) add(false);
		}

		private void add(boolean isFemale) {
			int x = random.nextInt(gridWidth);
			int y = random.nextInt(gridHeight);
			Agent a = new Agent(x, y, isFemale, random.nextInt((int) maxAttractiveness) + 1);
			a.event = schedule.scheduleRepeating(a);
			sparseSpace.setObjectLocation(a, random.nextInt(gridWidth), random.nextInt(gridHeight));
			if (nonSpatialModel) (isFemale ? female : male).add(a);
		}
	}

	/** The model's data collector, minus the charts, plus a gap measure. */
	static class HeadlessExperimenter extends Experimenter {
		double sumGap = 0;

		HeadlessExperimenter(Environment state) {
			super("unused.txt", "data", state, null, "%.3f", new String[] {});
		}

		public void getData(double x, double y) {
			super.getData(x, y);
			sumGap += Math.abs(x - y);
		}

		public void pairCorrelation(Environment state) {}
		public void attractiveness(Environment state) {}
		public void attractivenessDistribution(Environment state) {}
	}

	static class Setting {
		String part;
		Rule rule = Rule.ATTRACTIVE;
		double choosiness = 3, maxAttractiveness = 10, maxFrustration = 50;
		boolean spatial = false, replacement = false;
		int perSex = 1000, radius = 1;

		Setting(String part) { this.part = part; }
		Setting rule(Rule r) { rule = r; return this; }
		Setting choosiness(double c) { choosiness = c; return this; }
		Setting maxAttractiveness(double m) { maxAttractiveness = m; return this; }
		Setting maxFrustration(double m) { maxFrustration = m; return this; }
		Setting spatial(boolean s) { spatial = s; return this; }
		Setting replacement(boolean r) { replacement = r; return this; }
		Setting perSex(int n) { perSex = n; return this; }
		Setting radius(int r) { radius = r; return this; }
	}

	static List<Setting> settings() {
		List<Setting> all = new ArrayList<>();
		for (boolean repl : new boolean[] {false, true})
			for (Rule r : Rule.values())
				for (int c = 1; c <= 3; c++)
					all.add(new Setting("choosiness").rule(r).choosiness(c).replacement(repl));
		for (Rule r : Rule.values())
			for (int m : new int[] {5, 10, 100})
				all.add(new Setting("maxAttractiveness").rule(r).maxAttractiveness(m));
		for (boolean spatial : new boolean[] {false, true})
			for (int f : new int[] {10, 30, 50, 100})
				all.add(new Setting("maxFrustration").rule(Rule.MIXED2_FRUSTRATION)
						.maxFrustration(f).spatial(spatial).replacement(true));
		for (boolean repl : new boolean[] {false, true})
			for (Rule r : Rule.values())
				for (boolean spatial : new boolean[] {false, true})
					all.add(new Setting("space").rule(r).spatial(spatial).replacement(repl));
		for (int n : new int[] {100, 1000, 4000})
			for (int radius : new int[] {1, 20})
				all.add(new Setting("population").rule(Rule.MIXED).spatial(true)
						.replacement(true).perSex(n).radius(radius));
		return all;
	}

	static String run(Setting s, long seed) {
		HeadlessEnvironment env = new HeadlessEnvironment(seed);
		env.rule = s.rule;
		env.choosiness = s.choosiness;
		env.maxAttractiveness = s.maxAttractiveness;
		env.maxFrustration = s.maxFrustration;
		env.nonSpatialModel = !s.spatial;
		env.replacement = s.replacement;
		env.males = env.females = s.perSex;
		env.dateSearchRadius = s.radius;
		HeadlessExperimenter exp = new HeadlessExperimenter(env);
		env.observer = exp;
		env.start();

		double rAtHalf = Double.NaN;
		int stepsToHalf = -1, stepsTo90 = -1, steps = 0;
		while (steps < 1000 && env.schedule.step(env)) {
			steps++;
			if (stepsToHalf < 0 && exp.n >= 0.5 * s.perSex) {
				stepsToHalf = steps;
				rAtHalf = exp.correlation();
			}
			if (stepsTo90 < 0 && exp.n >= 0.9 * s.perSex) stepsTo90 = steps;
		}
		return String.format(Locale.US, "%s,%s,%.0f,%.0f,%.0f,%b,%b,%d,%d,%d,%d,%d,%d,%d,%.4f,%.4f,%.4f",
				s.part, s.rule, s.choosiness, s.maxAttractiveness, s.maxFrustration, s.spatial,
				s.replacement, s.perSex, s.radius, seed, steps, exp.n, stepsToHalf, stepsTo90,
				rAtHalf, exp.correlation(), exp.sumGap / exp.n);
	}

	public static void main(String[] args) throws Exception {
		int runs = args.length > 1 ? Integer.parseInt(args[1]) : 20;
		List<Setting> all = settings();
		if (args.length > 2) all.removeIf(s -> !s.part.equals(args[2]));
		try (PrintWriter out = new PrintWriter(args[0])) {
			out.println("part,rule,choosiness,maxAttractiveness,maxFrustration,spatial,replacement,"
					+ "perSex,radius,seed,steps,pairs,stepsToHalf,stepsTo90,rAtHalf,rFinal,meanGap");
			for (Setting s : all) {
				java.util.stream.LongStream.rangeClosed(1, runs).parallel()
						.mapToObj(seed -> run(s, seed)).toList().forEach(out::println);
				out.flush();
			}
		}
		System.out.println(all.size() + " settings x " + runs + " runs written to " + args[0]);
	}
}
