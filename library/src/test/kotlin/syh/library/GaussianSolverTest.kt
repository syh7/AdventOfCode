package syh.library

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class GaussianSolverTest {

    @Test
    fun testSolveGaussianSquareUnique() {
        // 2x + y = 5
        // x + 3y = 10
        // Solution: x = 1, y = 3
        val matrix = arrayOf(
            doubleArrayOf(2.0, 1.0),
            doubleArrayOf(1.0, 3.0)
        )
        val b = doubleArrayOf(5.0, 10.0)

        val sol = GaussianSolver.solveGaussian(matrix, b)
        assertNotNull(sol)
        assertEquals(1.0, sol!![0], 1e-8)
        assertEquals(3.0, sol[1], 1e-8)
    }

    @Test
    fun testSolveGaussianSingularReturnsNull() {
        // 2x + 2y = 4
        // x + y = 2 (infinitely many solutions, no unique solution)
        val matrix = arrayOf(
            doubleArrayOf(2.0, 2.0),
            doubleArrayOf(1.0, 1.0)
        )
        val b = doubleArrayOf(4.0, 2.0)

        val sol = GaussianSolver.solveGaussian(matrix, b)
        assertNull(sol)
    }

    @Test
    fun testSolveRrefInconsistent() {
        // x + y = 2
        // x + y = 5
        val matrix = arrayOf(
            doubleArrayOf(1.0, 1.0),
            doubleArrayOf(1.0, 1.0)
        )
        val b = doubleArrayOf(2.0, 5.0)

        val result = GaussianSolver.solveRref(matrix, b)
        assertTrue(result is GaussianSolver.LinearSystemResult.Inconsistent)
    }

    @Test
    fun testSolveRrefInfinite() {
        // x + y + z = 6
        val matrix = arrayOf(
            doubleArrayOf(1.0, 1.0, 1.0)
        )
        val b = doubleArrayOf(6.0)

        val result = GaussianSolver.solveRref(matrix, b)
        assertTrue(result is GaussianSolver.LinearSystemResult.Infinite)
        val inf = result as GaussianSolver.LinearSystemResult.Infinite
        assertEquals(6.0, inf.particular[0], 1e-8)
        assertEquals(2, inf.nullSpaceBasis.size)
        assertEquals(listOf(1, 2), inf.freeCols)
    }

    @Test
    fun testSolveLeastSquares() {
        // Overdetermined 2D line fit: y = m*x + c
        // points: (0, 1), (1, 2), (2, 2.9) => exact least squares: m = 0.95, c = 1.0166667
        val matrix = arrayOf(
            doubleArrayOf(0.0, 1.0),
            doubleArrayOf(1.0, 1.0),
            doubleArrayOf(2.0, 1.0)
        )
        val b = doubleArrayOf(1.0, 2.0, 2.9)

        val sol = GaussianSolver.solveLeastSquares(matrix, b)
        assertNotNull(sol)
        assertEquals(0.95, sol!![0], 1e-6)
        assertEquals(1.01666667, sol[1], 1e-6)
    }

    @Test
    fun testSolveMinimalSumMatchesYear2025Day10() {
        // Line 1: [.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}
        // 4 counters, 6 buttons
        val coeff1 = Array(4) { IntArray(6) }
        val buttons1 = listOf(listOf(3), listOf(1, 3), listOf(2), listOf(2, 3), listOf(0, 2), listOf(0, 1))
        for (b in buttons1.indices) {
            for (idx in buttons1[b]) {
                if (idx < 4) coeff1[idx][b] = 1
            }
        }
        val target1 = intArrayOf(3, 5, 4, 7)
        val res1 = GaussianSolver.solveMinimalSum(coeff1, target1)
        assertEquals(10L, res1)

        // Line 2: [...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}
        val coeff2 = Array(5) { IntArray(5) }
        val buttons2 = listOf(listOf(0, 2, 3, 4), listOf(2, 3), listOf(0, 4), listOf(0, 1, 2), listOf(1, 2, 3, 4))
        for (b in buttons2.indices) {
            for (idx in buttons2[b]) {
                if (idx < 5) coeff2[idx][b] = 1
            }
        }
        val target2 = intArrayOf(7, 5, 12, 7, 2)
        val res2 = GaussianSolver.solveMinimalSum(coeff2, target2)
        assertEquals(12L, res2)

        // Line 3: [.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}
        val coeff3 = Array(6) { IntArray(4) }
        val buttons3 = listOf(listOf(0, 1, 2, 3, 4), listOf(0, 3, 4), listOf(0, 1, 2, 4, 5), listOf(1, 2))
        for (b in buttons3.indices) {
            for (idx in buttons3[b]) {
                if (idx < 6) coeff3[idx][b] = 1
            }
        }
        val target3 = intArrayOf(10, 11, 11, 5, 10, 5)
        val res3 = GaussianSolver.solveMinimalSum(coeff3, target3)
        assertEquals(11L, res3)

        assertEquals(33L, res1 + res2 + res3)
    }
}
