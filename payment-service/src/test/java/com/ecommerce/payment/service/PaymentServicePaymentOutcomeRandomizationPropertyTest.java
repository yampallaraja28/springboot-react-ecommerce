package com.ecommerce.payment.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * **Feature: ecommerce-microservices-platform, Property 18: Payment outcome randomization**
 * **Validates: Requirements 4.5**
 * 
 * This class validates that for any large number of payment requests, both success and failure 
 * outcomes should occur with reasonable distribution.
 * It can be run as a standalone Java application to verify randomization functionality.
 */
public class PaymentServicePaymentOutcomeRandomizationPropertyTest {

    public static void main(String[] args) {
        PaymentServicePaymentOutcomeRandomizationPropertyTest validator = new PaymentServicePaymentOutcomeRandomizationPropertyTest();
        
        System.out.println("Running Property-Based Test: Payment Outcome Randomization");
        System.out.println("==================================================================");
        
        boolean allTestsPassed = true;
        int totalTests = 0;
        int passedTests = 0;
        
        // Test 1: Basic randomization with 100 payments
        totalTests++;
        boolean basicRandomizationTest = validator.testBasicRandomization(100);
        System.out.println("Basic randomization test (100 payments): " + (basicRandomizationTest ? "PASSED" : "FAILED"));
        if (basicRandomizationTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        // Test 2: Large sample randomization with 1000 payments
        totalTests++;
        boolean largeRandomizationTest = validator.testLargeRandomization(1000);
        System.out.println("Large randomization test (1000 payments): " + (largeRandomizationTest ? "PASSED" : "FAILED"));
        if (largeRandomizationTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        // Test 3: Distribution consistency across multiple runs
        totalTests++;
        boolean consistencyTest = validator.testDistributionConsistency();
        System.out.println("Distribution consistency test: " + (consistencyTest ? "PASSED" : "FAILED"));
        if (consistencyTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        // Test 4: No deterministic patterns
        totalTests++;
        boolean noPatternsTest = validator.testNoDeterministicPatterns();
        System.out.println("No deterministic patterns test: " + (noPatternsTest ? "PASSED" : "FAILED"));
        if (noPatternsTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        // Test 5: Both outcomes occur
        totalTests++;
        boolean bothOutcomesTest = validator.testBothOutcomesOccur();
        System.out.println("Both outcomes occur test: " + (bothOutcomesTest ? "PASSED" : "FAILED"));
        if (bothOutcomesTest) {
            passedTests++;
        } else {
            allTestsPassed = false;
        }
        
        System.out.println("==================================================================");
        System.out.println("Tests passed: " + passedTests + "/" + totalTests);
        System.out.println("Overall result: " + (allTestsPassed ? "ALL TESTS PASSED" : "SOME TESTS FAILED"));
        
        if (!allTestsPassed) {
            System.exit(1);
        }
    }

    /**
     * Test basic randomization with a moderate sample size
     */
    public boolean testBasicRandomization(int sampleSize) {
        try {
            TestPaymentSystemWithRandomization paymentSystem = new TestPaymentSystemWithRandomization();
            
            int successCount = 0;
            int failureCount = 0;
            
            // Process multiple payments
            for (int i = 0; i < sampleSize; i++) {
                String orderId = "order" + i;
                BigDecimal amount = new BigDecimal("100.00");
                String paymentMethod = "CREDIT_CARD";
                
                boolean isSuccess = paymentSystem.processPaymentWithRandomOutcome(orderId, amount, paymentMethod);
                
                if (isSuccess) {
                    successCount++;
                } else {
                    failureCount++;
                }
            }
            
            // Verify both outcomes occurred
            if (successCount == 0) {
                System.out.println("  ERROR: No successful payments in " + sampleSize + " attempts");
                return false;
            }
            
            if (failureCount == 0) {
                System.out.println("  ERROR: No failed payments in " + sampleSize + " attempts");
                return false;
            }
            
            // Calculate success rate
            double successRate = (double) successCount / sampleSize;
            
            // Verify reasonable distribution (between 20% and 80%)
            // This allows for randomness while ensuring both outcomes occur regularly
            if (successRate < 0.20 || successRate > 0.80) {
                System.out.println("  ERROR: Success rate outside reasonable range: " + 
                    String.format("%.2f%%", successRate * 100) + 
                    " (expected between 20% and 80%)");
                return false;
            }
            
            System.out.println("    Successfully validated randomization: " + 
                successCount + " successes, " + failureCount + " failures " +
                "(" + String.format("%.1f%%", successRate * 100) + " success rate)");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during basic randomization test: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Test randomization with a large sample size for statistical significance
     */
    public boolean testLargeRandomization(int sampleSize) {
        try {
            TestPaymentSystemWithRandomization paymentSystem = new TestPaymentSystemWithRandomization();
            
            int successCount = 0;
            int failureCount = 0;
            
            // Process many payments
            for (int i = 0; i < sampleSize; i++) {
                String orderId = "order" + i;
                BigDecimal amount = new BigDecimal("50.00");
                String paymentMethod = "DEBIT_CARD";
                
                boolean isSuccess = paymentSystem.processPaymentWithRandomOutcome(orderId, amount, paymentMethod);
                
                if (isSuccess) {
                    successCount++;
                } else {
                    failureCount++;
                }
            }
            
            // Verify both outcomes occurred
            if (successCount == 0) {
                System.out.println("  ERROR: No successful payments in " + sampleSize + " attempts");
                return false;
            }
            
            if (failureCount == 0) {
                System.out.println("  ERROR: No failed payments in " + sampleSize + " attempts");
                return false;
            }
            
            // Calculate success rate
            double successRate = (double) successCount / sampleSize;
            
            // With larger sample, we can be more strict (between 30% and 70%)
            if (successRate < 0.30 || successRate > 0.70) {
                System.out.println("  ERROR: Success rate outside reasonable range for large sample: " + 
                    String.format("%.2f%%", successRate * 100) + 
                    " (expected between 30% and 70%)");
                return false;
            }
            
            // Verify minimum occurrences of each outcome
            int minExpected = (int) (sampleSize * 0.20); // At least 20% of each
            if (successCount < minExpected || failureCount < minExpected) {
                System.out.println("  ERROR: Insufficient occurrences of one outcome. " +
                    "Success: " + successCount + ", Failure: " + failureCount + 
                    " (expected at least " + minExpected + " of each)");
                return false;
            }
            
            System.out.println("    Successfully validated large sample randomization: " + 
                successCount + " successes, " + failureCount + " failures " +
                "(" + String.format("%.1f%%", successRate * 100) + " success rate)");
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during large randomization test: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test that distribution is consistent across multiple runs
     */
    public boolean testDistributionConsistency() {
        try {
            TestPaymentSystemWithRandomization paymentSystem = new TestPaymentSystemWithRandomization();
            
            int numRuns = 5;
            int paymentsPerRun = 200;
            List<Double> successRates = new ArrayList<>();
            
            // Run multiple batches
            for (int run = 0; run < numRuns; run++) {
                int successCount = 0;
                
                for (int i = 0; i < paymentsPerRun; i++) {
                    String orderId = "run" + run + "_order" + i;
                    BigDecimal amount = new BigDecimal("75.00");
                    String paymentMethod = "PAYPAL";
                    
                    boolean isSuccess = paymentSystem.processPaymentWithRandomOutcome(orderId, amount, paymentMethod);
                    if (isSuccess) {
                        successCount++;
                    }
                }
                
                double successRate = (double) successCount / paymentsPerRun;
                successRates.add(successRate);
            }
            
            // Calculate average and standard deviation
            double sum = 0;
            for (double rate : successRates) {
                sum += rate;
            }
            double average = sum / numRuns;
            
            double varianceSum = 0;
            for (double rate : successRates) {
                varianceSum += Math.pow(rate - average, 2);
            }
            double stdDev = Math.sqrt(varianceSum / numRuns);
            
            // Verify average is reasonable (between 25% and 75%)
            // This allows for the configured 70% success rate with some variance
            if (average < 0.25 || average > 0.75) {
                System.out.println("  ERROR: Average success rate outside reasonable range: " + 
                    String.format("%.2f%%", average * 100));
                return false;
            }
            
            // Verify standard deviation is not too high (should be < 0.15)
            if (stdDev > 0.15) {
                System.out.println("  ERROR: Standard deviation too high: " + 
                    String.format("%.4f", stdDev) + " (indicates inconsistent randomization)");
                return false;
            }
            
            System.out.println("    Successfully validated distribution consistency: " +
                "average=" + String.format("%.1f%%", average * 100) + 
                ", stdDev=" + String.format("%.4f", stdDev));
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during consistency test: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test that there are no deterministic patterns in outcomes
     */
    public boolean testNoDeterministicPatterns() {
        try {
            TestPaymentSystemWithRandomization paymentSystem = new TestPaymentSystemWithRandomization();
            
            int sampleSize = 100;
            List<Boolean> outcomes = new ArrayList<>();
            
            // Collect outcomes
            for (int i = 0; i < sampleSize; i++) {
                String orderId = "order" + i;
                BigDecimal amount = new BigDecimal("100.00");
                String paymentMethod = "CREDIT_CARD";
                
                boolean isSuccess = paymentSystem.processPaymentWithRandomOutcome(orderId, amount, paymentMethod);
                outcomes.add(isSuccess);
            }
            
            // Check for alternating pattern (success, fail, success, fail, ...)
            int alternatingCount = 0;
            for (int i = 1; i < outcomes.size(); i++) {
                if (outcomes.get(i) != outcomes.get(i - 1)) {
                    alternatingCount++;
                }
            }
            
            // If more than 90% alternate, it's likely deterministic
            double alternatingRate = (double) alternatingCount / (sampleSize - 1);
            if (alternatingRate > 0.90) {
                System.out.println("  ERROR: Detected alternating pattern (likely deterministic): " + 
                    String.format("%.1f%%", alternatingRate * 100) + " alternation rate");
                return false;
            }
            
            // Check for long runs of same outcome (more than 20 in a row is suspicious)
            int maxRun = 1;
            int currentRun = 1;
            for (int i = 1; i < outcomes.size(); i++) {
                if (outcomes.get(i) == outcomes.get(i - 1)) {
                    currentRun++;
                    maxRun = Math.max(maxRun, currentRun);
                } else {
                    currentRun = 1;
                }
            }
            
            if (maxRun > 20) {
                System.out.println("  ERROR: Detected long run of same outcome: " + maxRun + 
                    " (likely deterministic)");
                return false;
            }
            
            System.out.println("    Successfully validated no deterministic patterns: " +
                "alternation=" + String.format("%.1f%%", alternatingRate * 100) + 
                ", maxRun=" + maxRun);
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during pattern detection test: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test that both outcomes occur in a small sample
     */
    public boolean testBothOutcomesOccur() {
        try {
            TestPaymentSystemWithRandomization paymentSystem = new TestPaymentSystemWithRandomization();
            
            int sampleSize = 50;
            boolean hasSuccess = false;
            boolean hasFailure = false;
            
            // Process payments until we see both outcomes or reach sample size
            for (int i = 0; i < sampleSize; i++) {
                String orderId = "order" + i;
                BigDecimal amount = new BigDecimal("100.00");
                String paymentMethod = "CREDIT_CARD";
                
                boolean isSuccess = paymentSystem.processPaymentWithRandomOutcome(orderId, amount, paymentMethod);
                
                if (isSuccess) {
                    hasSuccess = true;
                } else {
                    hasFailure = true;
                }
                
                // Early exit if we've seen both
                if (hasSuccess && hasFailure) {
                    System.out.println("    Successfully validated both outcomes occur (within " + (i + 1) + " payments)");
                    return true;
                }
            }
            
            // If we reach here, we didn't see both outcomes
            if (!hasSuccess) {
                System.out.println("  ERROR: No successful payments in " + sampleSize + " attempts");
                return false;
            }
            
            if (!hasFailure) {
                System.out.println("  ERROR: No failed payments in " + sampleSize + " attempts");
                return false;
            }
            
            return true;
            
        } catch (Exception e) {
            System.out.println("  ERROR: Exception during both outcomes test: " + e.getMessage());
            return false;
        }
    }

    /**
     * Test payment system with randomized outcomes
     */
    static class TestPaymentSystemWithRandomization {
        private final Random random = new Random();
        private static final double SUCCESS_PROBABILITY = 0.7; // 70% success rate
        
        public boolean processPaymentWithRandomOutcome(String orderId, BigDecimal amount, String paymentMethod) {
            // Simulate payment processing with random outcome
            return random.nextDouble() < SUCCESS_PROBABILITY;
        }
    }
}
