package syh.library

import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToLong

/**
 * Unified linear solver providing:
 * 1. [solveGaussian]: Solves square (n x n) linear systems Ax = b.
 * 2. [solveRref]: Solves rectangular (m x n) linear systems using Gauss-Jordan elimination to RREF.
 * 3. [solveLeastSquares]: Solves overdetermined systems by minimizing ||Ax - b||^2 via normal equations.
 * 4. [solveMinimalSum]: Solves linear systems over non-negative integers minimizing the total sum of variables.
 */
object GaussianSolver {

    sealed class LinearSystemResult {
        object Inconsistent : LinearSystemResult()
        data class Unique(val solution: DoubleArray) : LinearSystemResult()
        data class Infinite(
            val particular: DoubleArray,
            val nullSpaceBasis: List<DoubleArray>,
            val freeCols: List<Int> = emptyList()
        ) : LinearSystemResult()
    }

    /**
     * Solves any m x n linear system Ax = b using Gauss-Jordan elimination to Reduced Row Echelon Form (RREF).
     *
     * @param matrix An m x n coefficient matrix.
     * @param b Right-hand side vector of size at least m.
     * @param epsilon Tolerance for detecting zero pivots and consistency.
     * @return [LinearSystemResult.Inconsistent] if no solution exists,
     *         [LinearSystemResult.Unique] if exactly one solution exists, or
     *         [LinearSystemResult.Infinite] with a particular solution, null-space basis, and free column indices.
     */
    fun solveRref(
        matrix: Array<DoubleArray>,
        b: DoubleArray,
        epsilon: Double = 1e-10
    ): LinearSystemResult {
        val rows = matrix.size
        if (rows == 0) {
            return LinearSystemResult.Unique(DoubleArray(0))
        }
        val cols = matrix[0].size
        require(b.size >= rows) { "Vector b size (${b.size}) must be at least matrix row count ($rows)." }

        // Build augmented matrix [A | b]
        val aug = Array(rows) { r ->
            DoubleArray(cols + 1) { c -> if (c < cols) matrix[r][c] else b[r] }
        }

        val pivotCols = mutableListOf<Int>()
        var pivotRow = 0

        // Forward and backward elimination to RREF
        for (col in 0..<cols) {
            if (pivotRow >= rows) break

            // Partial pivoting: find row with largest absolute value in current column
            var maxRow = pivotRow
            for (r in pivotRow + 1..<rows) {
                if (abs(aug[r][col]) > abs(aug[maxRow][col])) {
                    maxRow = r
                }
            }

            if (abs(aug[maxRow][col]) <= epsilon) continue // Free variable column

            // Swap pivot row into place
            val temp = aug[pivotRow]
            aug[pivotRow] = aug[maxRow]
            aug[maxRow] = temp

            // Normalize pivot row so pivot element becomes 1.0
            val pivotVal = aug[pivotRow][col]
            for (c in col..cols) {
                aug[pivotRow][c] /= pivotVal
            }

            // Eliminate entries in this column across all other rows (above and below)
            for (r in 0..<rows) {
                if (r != pivotRow && abs(aug[r][col]) > epsilon) {
                    val factor = aug[r][col]
                    for (c in col..cols) {
                        aug[r][c] -= factor * aug[pivotRow][c]
                    }
                }
            }

            pivotCols.add(col)
            pivotRow++
        }

        // Check for inconsistency: [0 0 ... 0 | non-zero]
        for (r in pivotRow..<rows) {
            if (abs(aug[r][cols]) > epsilon) {
                return LinearSystemResult.Inconsistent
            }
        }

        // Extract particular solution (setting all free variables to 0)
        val particular = DoubleArray(cols)
        for (i in pivotCols.indices) {
            particular[pivotCols[i]] = aug[i][cols]
        }

        if (pivotCols.size == cols) {
            return LinearSystemResult.Unique(particular)
        }

        // Extract null-space basis vectors for free variables
        val pivotSet = pivotCols.toSet()
        val freeCols = (0..<cols).filter { it !in pivotSet }
        val basis = freeCols.map { freeCol ->
            val vec = DoubleArray(cols)
            vec[freeCol] = 1.0
            for (i in pivotCols.indices) {
                vec[pivotCols[i]] = -aug[i][freeCol]
            }
            vec
        }

        return LinearSystemResult.Infinite(particular, basis, freeCols)
    }

    /**
     * Solves a regular square (n x n) linear system Ax = b.
     * Reuses [solveRref].
     *
     * @param matrix An n x n coefficient matrix.
     * @param b Right-hand side vector of size n.
     * @param epsilon Tolerance for detecting singular matrices.
     * @return The unique solution vector, or null if the system is singular or inconsistent.
     */
    fun solveGaussian(
        matrix: Array<DoubleArray>,
        b: DoubleArray,
        epsilon: Double = 1e-10
    ): DoubleArray? {
        val n = b.size
        require(matrix.size == n && matrix.all { it.size == n }) {
            "Matrix must be square (${n}x${n}) matching vector b size ($n)."
        }
        return (solveRref(matrix, b, epsilon) as? LinearSystemResult.Unique)?.solution
    }

    /**
     * Solves an overdetermined (or general) system Ax = b by minimizing ||Ax - b||^2 via normal equations:
     * (A^T * A) x = A^T * b
     * Reuses [solveGaussian].
     *
     * @param matrix An m x n matrix.
     * @param b Right-hand side vector of size at least m.
     * @param epsilon Tolerance for singular matrix detection.
     * @return Least-squares solution vector, or null if normal equations are singular.
     */
    fun solveLeastSquares(
        matrix: Array<DoubleArray>,
        b: DoubleArray,
        epsilon: Double = 1e-10
    ): DoubleArray? {
        val rows = matrix.size
        val cols = matrix[0].size
        require(b.size >= rows) { "Vector b size (${b.size}) must be at least matrix row count ($rows)." }

        // Compute A^T * A (cols x cols)
        val ata = Array(cols) { i ->
            DoubleArray(cols) { j ->
                var sum = 0.0
                for (k in 0..<rows) sum += matrix[k][i] * matrix[k][j]
                sum
            }
        }

        // Compute A^T * b (size cols)
        val atb = DoubleArray(cols) { i ->
            var sum = 0.0
            for (k in 0..<rows) sum += matrix[k][i] * b[k]
            sum
        }

        return solveGaussian(ata, atb, epsilon)
    }

    /**
     * Solves a system of linear equations over non-negative integers (x_i in Z, x_i >= 0),
     * minimizing the total sum of variables sum(x_i).
     * Reuses [solveRref] and performs branch-and-bound enumeration over free variables.
     *
     * @param coefficients An m x n matrix of constraint coefficients.
     * @param targets Target right-hand side values of size m.
     * @param customUpperBounds Optional custom upper bounds per variable. If null, computed from targets.
     * @param epsilon Tolerance for integer and non-negativity checks.
     * @return The minimum sum of variables, or [Long.MAX_VALUE] if no non-negative integer solution exists.
     */
    fun solveMinimalSum(
        coefficients: Array<IntArray>,
        targets: IntArray,
        customUpperBounds: IntArray? = null,
        epsilon: Double = 1e-8
    ): Long {
        val numConstraints = targets.size
        if (numConstraints == 0 || coefficients.isEmpty() || coefficients[0].isEmpty()) {
            return if (targets.all { it == 0 }) 0L else Long.MAX_VALUE
        }

        val numVars = coefficients[0].size
        val matrix = Array(numConstraints) { r ->
            DoubleArray(numVars) { c -> coefficients[r][c].toDouble() }
        }
        val b = DoubleArray(numConstraints) { r -> targets[r].toDouble() }

        return when (val result = solveRref(matrix, b, epsilon)) {
            is LinearSystemResult.Inconsistent -> Long.MAX_VALUE

            is LinearSystemResult.Unique -> {
                val sol = result.solution
                if (isValidNonNegativeInteger(sol, epsilon)) {
                    sol.sumOf { it.roundToLong() }
                } else {
                    Long.MAX_VALUE
                }
            }

            is LinearSystemResult.Infinite -> {
                val bounds = customUpperBounds ?: computeUpperBounds(coefficients, targets, numVars)
                enumerateFreeVars(
                    freeCols = result.freeCols,
                    depth = 0,
                    freeValues = IntArray(result.freeCols.size),
                    upperBounds = bounds,
                    particular = result.particular,
                    basis = result.nullSpaceBasis,
                    numVars = numVars,
                    bestSoFar = Long.MAX_VALUE,
                    epsilon = epsilon
                )
            }
        }
    }

    private fun isValidNonNegativeInteger(values: DoubleArray, epsilon: Double): Boolean {
        for (v in values) {
            if (v < -epsilon) return false
            val rounded = v.roundToLong()
            if (abs(v - rounded) > epsilon) return false
        }
        return true
    }

    private fun computeUpperBounds(
        coefficients: Array<IntArray>,
        targets: IntArray,
        numVars: Int
    ): IntArray {
        val bounds = IntArray(numVars) { Int.MAX_VALUE }
        for (c in targets.indices) {
            for (v in 0..<numVars) {
                if (coefficients[c][v] > 0 && targets[c] >= 0) {
                    bounds[v] = min(bounds[v], targets[c] / coefficients[c][v])
                }
            }
        }
        val maxTarget = targets.filter { it >= 0 }.maxOrNull() ?: 0
        for (v in 0..<numVars) {
            if (bounds[v] == Int.MAX_VALUE) {
                bounds[v] = maxTarget
            }
        }
        return bounds
    }

    private fun enumerateFreeVars(
        freeCols: List<Int>,
        depth: Int,
        freeValues: IntArray,
        upperBounds: IntArray,
        particular: DoubleArray,
        basis: List<DoubleArray>,
        numVars: Int,
        bestSoFar: Long,
        epsilon: Double
    ): Long {
        if (depth == freeCols.size) {
            var total = 0L
            for (i in 0..<numVars) {
                var x = particular[i]
                for (k in freeValues.indices) {
                    x += freeValues[k] * basis[k][i]
                }
                if (x < -epsilon) return Long.MAX_VALUE
                val rounded = x.roundToLong()
                if (abs(x - rounded) > epsilon) return Long.MAX_VALUE
                total += rounded
            }
            return total
        }

        val col = freeCols[depth]
        val bound = upperBounds[col]
        var best = bestSoFar

        for (v in 0..bound) {
            freeValues[depth] = v
            val candidate = enumerateFreeVars(
                freeCols, depth + 1, freeValues, upperBounds,
                particular, basis, numVars, best, epsilon
            )
            if (candidate < best) {
                best = candidate
            }
        }
        return best
    }
}
