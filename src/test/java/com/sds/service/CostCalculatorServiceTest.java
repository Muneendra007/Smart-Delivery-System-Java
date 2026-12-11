package com.sds.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CostCalculatorServiceTest {

    private final CostCalculatorService calculator = new CostCalculatorService();

    @Test
    public void testBaseCalculationWithoutMultipliers() {
        // 50 + (100 * 2.0) + (4 * 5.0) = 270.0
        double cost = calculator.calculateDeliveryCost(100, 4.0, null, null);
        assertEquals(270.0, cost, 0.001);
    }

    @Test
    public void testVehicleAndPriorityMultipliers() {
        // Base: 50 + (100 * 2.0) + (2 * 5.0) = 260.0 -> Van (*1.2) = 312.0 -> EXPRESS (*1.5) = 468.0
        double cost = calculator.calculateDeliveryCost(100, 2.0, "Van", "EXPRESS");
        assertEquals(468.0, cost, 0.001);

        // Truck (*1.5) -> OVERNIGHT (*2.0) = 260.0 * 3.0 = 780.0
        double overnightCost = calculator.calculateDeliveryCost(100, 2.0, "Truck", "OVERNIGHT");
        assertEquals(780.0, overnightCost, 0.001);
    }
}
