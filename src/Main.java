public class Main {
    public static void main(String[] args) {
        PetriDish dish = new PetriDish("Dish A", 12);

        Microbe invalid = new Microbe("", "E.coli", 500, -3.0);
        System.out.println("Invalid input -> " + invalid);
        System.out.println();

        dish.add(new Microbe("Alikhan", "E.coli", 100, 1.0));
        dish.add(new Microbe("Tiny", "E.coli", 85, 0.5));
        dish.add(new Microbe("Heavy", "B.subtilis", 50, 10.0));
        dish.add(new Microbe("Swift", "B.subtilis", 65, 2.0));
        dish.add(new Microbe("Medium", "E.coli", 70, 1.5));
        dish.add(invalid);

        dish.printReport();
        for (int tick = 1; tick <= 8; tick++) {
            if (tick == 4) {
                System.out.println("Feeding the surviving colony before tick 4.");
                dish.feedAll(15);
            }
            int daughters = dish.tick();
            System.out.println("Daughters added this tick: " + daughters);
            int removed = dish.removeDead();
            if (removed > 0) {
                System.out.println("Dead microbes removed: " + removed);
            }
            dish.printReport();
        }

        System.out.println();
        System.out.println("Final dish: " + dish);
        Microbe strongest = dish.strongest();
        System.out.println("Strongest: " + (strongest == null ? "none" : strongest));
        System.out.printf(java.util.Locale.US, "Average energy: %.1f%n", dish.averageEnergy());
    }
}
