public class PetriTests {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name);
        }
    }

    public static void main(String[] args) {
        Microbe defaults = new Microbe(" ", null, -1, Double.NaN);
        check("blank name becomes microbe", defaults.getName().equals("microbe"));
        check("null species becomes unknown", defaults.getSpecies().equals("unknown"));
        check("invalid energy becomes 50", defaults.getEnergy() == 50);
        check("invalid size becomes 1.0", defaults.getSize() == 1.0);
        check("new microbe starts at generation 1 and alive", defaults.getGeneration() == 1 && defaults.isAlive());

        Microbe shortConstructor = new Microbe("Simple", "E.coli");
        check("two-argument constructor uses default energy", shortConstructor.getEnergy() == 50);
        check("two-argument constructor uses default size", shortConstructor.getSize() == 1.0);

        Microbe zeroEnergy = new Microbe("Zero", "E.coli", 0, 0.5);
        check("zero energy is valid and initially alive", zeroEnergy.getEnergy() == 0 && zeroEnergy.isAlive());

        Microbe naming = new Microbe("Name", "E.coli");
        check("setName rejects null", !naming.setName(null) && naming.getName().equals("Name"));
        check("setName rejects blank", !naming.setName("   ") && naming.getName().equals("Name"));
        check("setName accepts a valid name", naming.setName("NewName") && naming.getName().equals("NewName"));

        Microbe sizing = new Microbe("Sizer", "E.coli");
        check("setSize rejects NaN", !sizing.setSize(Double.NaN) && sizing.getSize() == 1.0);
        check("setSize rejects below minimum", !sizing.setSize(0.49));
        check("setSize accepts minimum boundary", sizing.setSize(0.5) && sizing.getSize() == 0.5);
        check("setSize accepts maximum boundary", sizing.setSize(10.0) && sizing.getSize() == 10.0);
        check("setSize rejects above maximum", !sizing.setSize(10.01));

        Microbe eater = new Microbe("Eater", "E.coli", 90, 1.0);
        check("eat rejects zero food", !eater.eat(0) && eater.getEnergy() == 90);
        check("eat rejects negative food", !eater.eat(-5) && eater.getEnergy() == 90);
        check("eat caps energy at 100 without overflow", eater.eat(Integer.MAX_VALUE) && eater.getEnergy() == 100);

        check("metabolism size 1.0 is 3", new Microbe("A", "E.coli", 50, 1.0).metabolism() == 3);
        check("metabolism size 1.5 is 5", new Microbe("B", "E.coli", 50, 1.5).metabolism() == 5);
        check("metabolism size 2.0 is 6", new Microbe("C", "E.coli", 50, 2.0).metabolism() == 6);

        Microbe living = new Microbe("Living", "E.coli", 10, 1.0);
        living.live();
        check("live subtracts metabolism", living.getEnergy() == 7 && living.isAlive());
        Microbe starving = new Microbe("Starving", "E.coli", 3, 1.0);
        starving.live();
        check("live sets energy to zero and kills at boundary", starving.getEnergy() == 0 && !starving.isAlive());
        starving.live();
        check("dead microbe does not live again", starving.getEnergy() == 0 && !starving.isAlive());
        check("dead microbe cannot eat", !starving.eat(20));

        check("energy 79 cannot divide", !new Microbe("No", "E.coli", 79, 1.0).canDivide());
        check("energy 80 can divide", new Microbe("Yes", "E.coli", 80, 1.0).canDivide());
        Microbe nonDivider = new Microbe("NoDiv", "E.coli", 79, 1.0);
        check("divide returns null below threshold", nonDivider.divide() == null && nonDivider.getEnergy() == 79);
        Microbe parent = new Microbe("Parent", "E.coli", 90, 1.5);
        Microbe daughter = parent.divide();
        check("division halves parent energy", parent.getEnergy() == 45);
        check("daughter has half energy", daughter != null && daughter.getEnergy() == 45);
        check("daughter has next generation name and number", daughter != null && daughter.getName().equals("Parent-g2") && daughter.getGeneration() == 2);
        check("daughter inherits species and size", daughter != null && daughter.getSpecies().equals("E.coli") && daughter.getSize() == 1.5);
        Microbe oddParent = new Microbe("Odd", "E.coli", 81, 1.0);
        Microbe oddDaughter = oddParent.divide();
        check("division uses integer half for odd energy", oddParent.getEnergy() == 40 && oddDaughter.getEnergy() == 40);

        PetriDish invalidDish = new PetriDish("  ", 0);
        check("blank dish label becomes dish", invalidDish.getLabel().equals("dish"));
        check("invalid capacity becomes 10", invalidDish.getCapacity() == 10);
        PetriDish dish = new PetriDish("Test Dish", 2);
        check("dish starts empty at tick zero", dish.getCount() == 0 && dish.getTickNumber() == 0);
        check("dish rejects null", !dish.add(null));
        Microbe first = new Microbe("First", "E.coli", 84, 1.0);
        Microbe second = new Microbe("Second", "B.subtilis", 60, 1.0);
        check("dish adds a microbe", dish.add(first));
        check("dish returns valid index", dish.get(0) == first);
        check("dish returns null for invalid indexes", dish.get(-1) == null && dish.get(1) == null);
        check("dish adds second microbe", dish.add(second));
        check("full dish rejects another microbe", !dish.add(new Microbe("Third", "E.coli")));
        dish.feedAll(10);
        check("feedAll feeds every microbe", first.getEnergy() == 94 && second.getEnergy() == 70);

        PetriDish tickDish = new PetriDish("Tick", 4);
        tickDish.add(new Microbe("Parent", "E.coli", 84, 1.0));
        int newDaughters = tickDish.tick();
        check("tick increments tick number", tickDish.getTickNumber() == 1);
        check("tick adds daughter after live phase", newDaughters == 1 && tickDish.getCount() == 2);
        check("daughter does not live during its birth tick", tickDish.get(1).getEnergy() == 40);

        PetriDish stats = new PetriDish("Stats", 4);
        Microbe tieFirst = new Microbe("TieFirst", "E.coli", 80, 1.0);
        Microbe tieSecond = new Microbe("TieSecond", "E.coli", 80, 1.0);
        Microbe low = new Microbe("Low", "E.coli", 40, 1.0);
        stats.add(tieFirst);
        stats.add(tieSecond);
        stats.add(low);
        check("countAlive counts living microbes", stats.countAlive() == 3);
        check("strongest keeps first microbe on tie", stats.strongest() == tieFirst);
        check("average energy uses living microbes", Math.abs(stats.averageEnergy() - (200.0 / 3.0)) < 0.0001);

        PetriDish emptyStats = new PetriDish("Empty", 2);
        check("average energy is zero when dish is empty", emptyStats.averageEnergy() == 0.0);
        Microbe doomed = new Microbe("Doomed", "E.coli", 1, 10.0);
        emptyStats.add(doomed);
        doomed.live();
        check("strongest is null when no microbe is alive", emptyStats.strongest() == null);
        check("average energy is zero when all microbes are dead", emptyStats.averageEnergy() == 0.0);

        PetriDish cleanup = new PetriDish("Cleanup", 5);
        Microbe keepA = new Microbe("KeepA", "E.coli", 50, 1.0);
        Microbe dieA = new Microbe("DieA", "E.coli", 1, 10.0);
        Microbe keepB = new Microbe("KeepB", "E.coli", 60, 1.0);
        Microbe dieB = new Microbe("DieB", "E.coli", 1, 10.0);
        cleanup.add(keepA);
        cleanup.add(dieA);
        cleanup.add(keepB);
        cleanup.add(dieB);
        dieA.live();
        dieB.live();
        check("removeDead returns number removed", cleanup.removeDead() == 2);
        check("removeDead compacts survivors in original order", cleanup.getCount() == 2 && cleanup.get(0) == keepA && cleanup.get(1) == keepB);
        check("removeDead clears freed cells", cleanup.get(2) == null);
        check("dish toString reports capacity and average", cleanup.toString().contains("2/5") && cleanup.toString().contains("avg energy 55.0"));
	PetriDish fullTick = new PetriDish("Full Tick", 1);
	Microbe fullParent = new Microbe("FullParent", "E.coli", 90, 1.0);
	fullTick.add(fullParent);

	int fullDaughters = fullTick.tick();

	check("full dish does not add a daughter",
        	fullDaughters == 0 && fullTick.getCount() == 1);

	check("full dish division behavior is consistent",
        	fullParent.getEnergy() == 43);
        System.out.println();
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println(failed == 0 ? "Result: ALL TESTS PASSED" : "Result: TESTS FAILED");
    }
}
