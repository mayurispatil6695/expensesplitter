package com.example.splitwise.service;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Optimizes settlements PER expense.
 * Each expense produces its own independent settlement list.
 */
@Service
public class AutoSettlementService {

    // ✅ Backward compatibility
    // Old code calling optimizeSettlements() will still work
    public List<Map<String, Object>> optimizeSettlements(Map<Long, Double> netBalances) {
        return optimizePerExpense(netBalances);
    }

    public List<Map<String, Object>> optimizePerExpense(Map<Long, Double> netBalances) {

        // Creditors (+)
        List<Map.Entry<Long, Double>> creditors = netBalances.entrySet().stream()
                .filter(e -> e.getValue() > 0.009)
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .collect(Collectors.toList());

        // Debtors (-)
        List<Map.Entry<Long, Double>> debtors = netBalances.entrySet().stream()
                .filter(e -> e.getValue() < -0.009)
                .sorted((a, b) -> Double.compare(a.getValue(), b.getValue()))
                .collect(Collectors.toList());

        List<Map<String, Object>> optimized = new ArrayList<>();
        int i = 0, j = 0;

        while (i < debtors.size() && j < creditors.size()) {

            Long debtor = debtors.get(i).getKey();
            double debtAmt = -debtors.get(i).getValue();

            Long creditor = creditors.get(j).getKey();
            double credAmt = creditors.get(j).getValue();

            double pay = Math.min(debtAmt, credAmt);

            optimized.add(Map.of(
                    "from", debtor,
                    "to", creditor,
                    "amount", Math.round(pay * 100.0) / 100.0
            ));

            debtAmt -= pay;
            credAmt -= pay;

            debtors.get(i).setValue(-debtAmt);
            creditors.get(j).setValue(credAmt);

            if (debtAmt < 0.01) i++;
            if (credAmt < 0.01) j++;
        }

        return optimized;
    }
}
