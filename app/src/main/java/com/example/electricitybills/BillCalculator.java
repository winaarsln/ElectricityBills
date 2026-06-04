package com.example.electricitybills;

public class BillCalculator {

    // Block rates in RM/kWh
    private static final double RATE_BLOCK1 = 0.218;  // 1-200 kWh
    private static final double RATE_BLOCK2 = 0.334;  // 201-300 kWh
    private static final double RATE_BLOCK3 = 0.516;  // 301-600 kWh
    private static final double RATE_BLOCK4 = 0.546;  // 601-1000 kWh

    /**
     * Calculates total charges before rebate.
     * @param units kWh used (1-1000)
     * @return total charge in RM
     */
    public static double calculateTotalCharges(double units) {
        double total = 0;

        if (units <= 0) return 0;

        // Block 1: 1-200 kWh
        double block1 = Math.min(units, 200);
        total += block1 * RATE_BLOCK1;

        // Block 2: 201-300 kWh
        if (units > 200) {
            double block2 = Math.min(units - 200, 100);
            total += block2 * RATE_BLOCK2;
        }

        // Block 3: 301-600 kWh
        if (units > 300) {
            double block3 = Math.min(units - 300, 300);
            total += block3 * RATE_BLOCK3;
        }

        // Block 4: 601-1000 kWh
        if (units > 600) {
            double block4 = units - 600;
            total += block4 * RATE_BLOCK4;
        }

        return total;
    }

    /**
     * Applies rebate percentage to get final cost.
     * @param totalCharges total before rebate
     * @param rebatePercent 0-5
     * @return final cost after rebate
     */
    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        return totalCharges - (totalCharges * rebatePercent / 100.0);
    }

    /**
     * Returns a human-readable breakdown string.
     */
    public static String getBreakdown(double units) {
        StringBuilder sb = new StringBuilder();

        if (units > 0) {
            double b1 = Math.min(units, 200);
            sb.append(String.format("%.0f kWh × RM 0.218 = RM %.2f", b1, b1 * RATE_BLOCK1));
        }
        if (units > 200) {
            double b2 = Math.min(units - 200, 100);
            sb.append(String.format("\n%.0f kWh × RM 0.334 = RM %.2f", b2, b2 * RATE_BLOCK2));
        }
        if (units > 300) {
            double b3 = Math.min(units - 300, 300);
            sb.append(String.format("\n%.0f kWh × RM 0.516 = RM %.2f", b3, b3 * RATE_BLOCK3));
        }
        if (units > 600) {
            double b4 = units - 600;
            sb.append(String.format("\n%.0f kWh × RM 0.546 = RM %.2f", b4, b4 * RATE_BLOCK4));
        }
        return sb.toString();
    }
}
