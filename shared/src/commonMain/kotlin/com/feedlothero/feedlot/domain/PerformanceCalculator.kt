package com.feedlothero.feedlot.domain

import kotlin.math.pow

object PerformanceCalculator {

    /**
     * Estimates Average Daily Gain (ADG) based on Dry Matter Intake and Ration NEG.
     * Formula based on simplified Net Energy system for finishing beef cattle.
     * 
     * @param lbsDMIntake Total lbs of Dry Matter consumed per day
     * @param negMcalPerCwt Net Energy for Gain of the ration (Mcal per 100 lbs)
     * @return Estimated daily gain in lbs
     */
    fun estimateDailyGain(lbsDMIntake: Double, negMcalPerCwt: Double): Double {
        if (lbsDMIntake <= 0 || negMcalPerCwt <= 0) return 0.0
        
        // Convert NEG from Mcal/cwt to Mcal/lb
        val negMcalPerLb = negMcalPerCwt / 100.0
        
        // Total energy available for gain (simplification: assumes maintenance is met)
        // In a real system, maintenance energy (NEM) is subtracted first.
        // For this app, we'll assume lbsDMIntake is the amount *after* maintenance.
        val totalEnergyForGain = lbsDMIntake * negMcalPerLb
        
        // Industry average: Approx 6.5 Mcal of NEG is required per lb of gain for finishing
        // This varies by cattle weight/type, but we'll use a standard divisor for the demo.
        return totalEnergyForGain / 0.65 
    }

    /**
     * Calculates Feed Conversion Ratio (FCR).
     * FCR = Lbs Feed (As-Fed or DM) / Lbs Gain
     */
    fun calculateFCR(lbsFeed: Double, lbsGain: Double): Double {
        if (lbsGain <= 0) return 0.0
        return lbsFeed / lbsGain
    }
}
