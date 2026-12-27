package com.example.core

import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow

data class CantorInterval(
    val start: Double,
    val end: Double
)

data class HammingAnalysis(
    val vectorLengthM: Int,
    val hammingDistanceD: Int,
    val similarityBeta: Double,
    val thresholdH: Double,
    val thresholdEps: Double,
    val maxDiscH: Int,
    val maxDiscEps: Int,
    val passesCoreH: Boolean,
    val passesEnvelopeEps: Boolean,
    val thresholdsDiverge: Boolean
)

data class CollatzMetrics(
    val seed: Int,
    val stepsToOne: Int,
    val peakValue: Long,
    val currentValue: Long,
    val entropyNormalized: Double,
    val entropyBits: Double,
    val recentTrail: List<Long>
)

object NeuroBinMath {
    const val DEFAULT_THRESHOLD_H = 0.9998
    const val DEFAULT_THRESHOLD_EPS = 0.9940

    /**
     * Exact normalized Hamming similarity: beta = 1 - d / m.
     * An edge satisfies beta >= t iff d <= floor(m * (1 - t)).
     */
    fun analyzeHamming(
        m: Int,
        d: Int,
        thresholdH: Double = DEFAULT_THRESHOLD_H,
        thresholdEps: Double = DEFAULT_THRESHOLD_EPS
    ): HammingAnalysis {
        val safeM = m.coerceAtLeast(1)
        val safeD = d.coerceIn(0, safeM)
        val safeH = thresholdH.coerceIn(0.0, 1.0)
        val safeEps = thresholdEps.coerceIn(0.0, 1.0)

        val beta = 1.0 - (safeD.toDouble() / safeM.toDouble())
        // Add tiny epsilon for floating point representation of exact decimals like 0.9998 & 0.9940
        val maxH = floor(safeM * (1.0 - safeH) + 1e-9).toInt().coerceAtLeast(0)
        val maxEps = floor(safeM * (1.0 - safeEps) + 1e-9).toInt().coerceAtLeast(0)

        return HammingAnalysis(
            vectorLengthM = safeM,
            hammingDistanceD = safeD,
            similarityBeta = beta,
            thresholdH = safeH,
            thresholdEps = safeEps,
            maxDiscH = maxH,
            maxDiscEps = maxEps,
            passesCoreH = safeD <= maxH,
            passesEnvelopeEps = safeD <= maxEps,
            thresholdsDiverge = maxH != maxEps
        )
    }

    /**
     * Generates the classical middle-third finite Cantor construction intervals at depth n.
     * Total intervals = 2^n, each of length 3^-n.
     */
    fun buildCantorIntervals(depthN: Int): List<CantorInterval> {
        val safeN = depthN.coerceIn(0, 7)
        var intervals = listOf(CantorInterval(0.0, 1.0))
        repeat(safeN) {
            intervals = intervals.flatMap { interval ->
                val third = (interval.end - interval.start) / 3.0
                listOf(
                    CantorInterval(interval.start, interval.start + third),
                    CantorInterval(interval.end - third, interval.end)
                )
            }
        }
        return intervals
    }

    fun cantorIntervalCount(depthN: Int): Int = 1 shl depthN.coerceIn(0, 20)

    fun cantorIntervalDenominator(depthN: Int): Long = 3.0.pow(depthN.coerceIn(0, 20).toDouble()).toLong()

    /**
     * Computes the Collatz (3x+1) trajectory and binary parity entropy for a given seed and cursor step.
     */
    fun computeCollatz(seed: Int, cursorStep: Int = 0): CollatzMetrics {
        val safeSeed = seed.coerceIn(1, 1_000_000)
        val sequence = mutableListOf<Long>()
        var current = safeSeed.toLong()
        var peak = current
        sequence.add(current)

        val maxIterations = 500
        var iter = 0
        while (current != 1L && iter < maxIterations) {
            current = if (current % 2L == 0L) current / 2L else current * 3L + 1L
            if (current > peak) peak = current
            sequence.add(current)
            iter++
        }

        // Binary parity Shannon entropy over the trajectory transitions
        val oddCount = sequence.count { it % 2L == 1L }.toDouble()
        val total = sequence.size.toDouble().coerceAtLeast(1.0)
        val pOdd = oddCount / total
        val pEven = 1.0 - pOdd
        val hBits = buildList {
            if (pOdd > 0.0) add(-pOdd * (ln(pOdd) / ln(2.0)))
            if (pEven > 0.0) add(-pEven * (ln(pEven) / ln(2.0)))
        }.sum()

        val activeIndex = if (sequence.isEmpty()) 0 else cursorStep.mod(sequence.size)
        val activeValue = sequence[activeIndex]
        // Combine parity entropy and local amplitude ratio into a responsive 0..1 gauge reading
        val amplitudeRatio = (ln(activeValue.toDouble() + 1.0) / ln(peak.toDouble() + 2.0)).coerceIn(0.0, 1.0)
        val gaugeNormalized = (0.55 * hBits + 0.45 * amplitudeRatio).coerceIn(0.0, 1.0)

        val trailStart = (activeIndex - 15).coerceAtLeast(0)
        val trail = sequence.subList(trailStart, (activeIndex + 1).coerceAtMost(sequence.size))

        return CollatzMetrics(
            seed = safeSeed,
            stepsToOne = (sequence.size - 1).coerceAtLeast(0),
            peakValue = peak,
            currentValue = activeValue,
            entropyNormalized = gaugeNormalized,
            entropyBits = hBits,
            recentTrail = trail
        )
    }

    /**
     * Generates a deterministic binary pulse string from a Collatz sequence window.
     */
    fun toBinaryPulseLine(seed: Int, length: Int = 48): String {
        val metrics = computeCollatz(seed, 0)
        val sb = StringBuilder(length)
        var v = seed.toLong()
        repeat(length) {
            sb.append(if (v % 2L == 0L) '0' else '1')
            v = if (v == 1L) (seed.toLong() + metrics.stepsToOne + it + 1L)
            else if (v % 2L == 0L) v / 2L
            else v * 3L + 1L
        }
        return sb.toString()
    }
}
