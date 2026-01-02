package fr.univamu.solver;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestQueens {

    // Crée un solver configuré pour le problème des N-Reines
    public Solver makeQueens(int n, boolean useAlwaysReduce) {
        Solver solver = new Solver();

        var queens = new Variable[n];
        var diagonals1 = new Variable[n];
        var diagonals2 = new Variable[n];

        for (int i = 0; i < n; i++) {
            queens[i] = solver.newVar("R" + i, 1, n);
            diagonals1[i] = solver.expression(queens[i], "+", i);
            diagonals2[i] = solver.expression(queens[i], "-", i);
        }

        solver.addAllDiffRelation(queens);
        solver.addAllDiffRelation(diagonals1);
        solver.addAllDiffRelation(diagonals2);


        solver.setVerbose(false);
        return solver;
    }

    @Test
    public void testQueens8AlwaysReduce() {
        Solver solver = makeQueens(8, true);
        long solutions = solver.solve();
        long nodes = solver.getNodesCounter();


        assertEquals(92, solver.solve());
        assertEquals(258987481L, solver.getNodesCounter());


        solver.reduceAndCheckIntervalsStrategy();
        assertEquals(92, solver.solve());
        assertEquals(87145L, solver.getNodesCounter());

        solver.Alwaysreduce();
        assertEquals(92, solver.solve());
        assertEquals(21L, solver.getNodesCounter());


    }
}
