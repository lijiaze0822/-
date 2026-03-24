package com.lta.algorithm;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 碳足迹核算模型。
 * 核算公式: CO2排放量(kg) = 运输距离(km) × 百公里油耗(L/100km) / 100 × 排放因子(kgCO2/L)
 *
 * 参数说明:
 *   - distance: 运输距离(km)
 *   - fuelConsumption: 百公里油耗(L/100km)或百公里电耗(kWh/100km)
 *   - emissionFactor: 排放因子，柴油约2.61 kgCO2/L，汽油约2.30 kgCO2/L，电力约0.581 kgCO2/kWh
 *   - weight: 货物重量(kg)，用于载重修正
 *   - maxLoad: 车辆最大载重(kg)
 *
 * 载重修正: 实际油耗 = 基础油耗 × (0.7 + 0.3 × 载重率)
 * 载重率 = 实际载重 / 最大载重，空车时修正系数为0.7，满载时为1.0
 */
public class CarbonCalculator {

    public static BigDecimal calculate(BigDecimal distance, BigDecimal fuelConsumption,
                                        BigDecimal emissionFactor, BigDecimal weight,
                                        BigDecimal maxLoad) {
        if (distance == null || fuelConsumption == null || emissionFactor == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal loadRatio = BigDecimal.ZERO;
        if (weight != null && maxLoad != null && maxLoad.compareTo(BigDecimal.ZERO) > 0) {
            loadRatio = weight.divide(maxLoad.multiply(new BigDecimal("1000")), 4, RoundingMode.HALF_UP);
            if (loadRatio.compareTo(BigDecimal.ONE) > 0) loadRatio = BigDecimal.ONE;
        }

        BigDecimal loadCorrection = new BigDecimal("0.7").add(new BigDecimal("0.3").multiply(loadRatio));
        BigDecimal adjustedFuel = fuelConsumption.multiply(loadCorrection);

        return distance
                .multiply(adjustedFuel)
                .divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP)
                .multiply(emissionFactor)
                .setScale(4, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateSimple(BigDecimal distance, BigDecimal fuelConsumption,
                                              BigDecimal emissionFactor) {
        return calculate(distance, fuelConsumption, emissionFactor, null, null);
    }
}
