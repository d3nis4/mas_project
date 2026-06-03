package smartclimate;

public class FuzzyController {

    public static String decideAction(double temperature, double humidity, double crowding) {

        double cold = decreasing(temperature, 18, 22);
        double comfortableTemp = triangle(temperature, 20, 22, 24);
        double hot = increasing(temperature, 23, 28);

        double dry = decreasing(humidity, 30, 45);
        double normalHumidity = triangle(humidity, 40, 50, 60);
        double humid = increasing(humidity, 55, 75);

        double empty = decreasing(crowding, 1, 3);
        double moderateCrowd = triangle(crowding, 3, 5, 7);
        double crowded = increasing(crowding, 6, 9);

        double heatScore = cold;
        double coolScore = hot;
        double dehumidifyScore = humid;
        double ventilateScore = Math.max(humid, crowded);
        double idleScore = Math.min(comfortableTemp, Math.min(normalHumidity, Math.max(empty, moderateCrowd)));

        System.out.println("[Fuzzy] cold=" + round(cold)
                + " hot=" + round(hot)
                + " humid=" + round(humid)
                + " crowded=" + round(crowded));

        double max = idleScore;
        String action = "IDLE";

        if (heatScore > max) {
            max = heatScore;
            action = "HEAT";
        }

        if (coolScore > max) {
            max = coolScore;
            action = "COOL";
        }

        if (dehumidifyScore > max) {
            max = dehumidifyScore;
            action = "DEHUMIDIFY";
        }

        if (ventilateScore > max) {
            max = ventilateScore;
            action = "VENTILATE";
        }

        return action;
    }

    private static double triangle(double x, double a, double b, double c) {
        if (x <= a || x >= c) {
            return 0.0;
        }
        if (x == b) {
            return 1.0;
        }
        if (x < b) {
            return (x - a) / (b - a);
        }
        return (c - x) / (c - b);
    }

    private static double increasing(double x, double a, double b) {
        if (x <= a) {
            return 0.0;
        }
        if (x >= b) {
            return 1.0;
        }
        return (x - a) / (b - a);
    }

    private static double decreasing(double x, double a, double b) {
        if (x <= a) {
            return 1.0;
        }
        if (x >= b) {
            return 0.0;
        }
        return (b - x) / (b - a);
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}