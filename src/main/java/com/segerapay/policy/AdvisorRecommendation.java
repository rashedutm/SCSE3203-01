package com.segerapay.policy;

import java.math.BigDecimal;
import java.util.List;

public record AdvisorRecommendation(
        boolean available,
        BigDecimal balance,
        BigDecimal reserve,
        BigDecimal idleAmount,
        BigDecimal recommendedAmount,
        ReinvestmentProduct product,
        BigDecimal estimatedAnnualReturn,
        BigDecimal projectedFiveYearGain,
        List<BigDecimal> cashProjection,
        List<BigDecimal> investmentProjection) {
}
