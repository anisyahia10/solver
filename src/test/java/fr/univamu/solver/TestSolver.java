
package fr.univamu.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.List;

public class TestSolver {




    @Test
    void testAddRelationWithConstantReducesDomain() {
        ProblemBuilder pb = new ProblemBuilder();


        Variable X = pb.newVar("X", 1, 20);

        pb.addRelation(X, ">", 10);


        Problem problem = pb.builder();


        assertEquals(11, X.getMin(), "Le domaine minimum de X doit être reduit à 11");
        assertEquals(20, X.getMax(), "Le domaine maximum de X reste 20");


        assertTrue(problem.constraints().isEmpty(), "Aucune contrainte inutile ne doit être créée pour une constante");
    }


    @Test
    void testAddRelationWithConstantLessThan() {
        ProblemBuilder pb = new ProblemBuilder();

        Variable X = pb.newVar("X", 1, 20);

        pb.addRelation(X, "<", 15);

        Problem problem = pb.builder();


        assertEquals(1, X.getMin(), "Le domaine minimum reste 1");
        assertEquals(14, X.getMax(), "Le domaine maximum de X doit être réduit à 14");

        assertTrue(problem.constraints().isEmpty(), "Aucune contrainte inutile ne doit être créée pour une constante");
    }

    @Test
    void testAddRelationWithConstantEquals() {
        ProblemBuilder pb = new ProblemBuilder();

        Variable X = pb.newVar("X", 1, 20);

        pb.addRelation(X, "=", 7);

        Problem problem = pb.builder();


        assertEquals(7, X.getMin(), "Le domaine minimum de X doit être 7");
        assertEquals(7, X.getMax(), "Le domaine maximum de X doit être 7");

        assertTrue(problem.constraints().isEmpty(), "Aucune contrainte inutile ne doit être créée pour une constante");
    }

    @Test
    void testExpressionAvoidsUnnecessaryAnonymousVariables() {
        ProblemBuilder pb = new ProblemBuilder();

        // Création des variables nommées
        Variable A = pb.newVar("A", 1, 10);
        Variable B = pb.newVar("B", 1, 10);

        // Expression A + 2 = B
        pb.expression(A, "+", 2, "=", B);

        // Construire le problème
        Problem problem = pb.builder();

        // Vérifier que les variables contiennent exactement 3 variables (A, B, et la constante T1)
        List<Variable> variables = problem.variables();
        assertEquals(3, variables.size(), "Il doit y avoir 3 variables : A, B et la constante 2");

        // Vérifier que B est utilisé directement comme résultat (pas de T2 inutile)
        boolean hasBAsResult = problem.constraints().stream()
                .anyMatch(c -> c.result() == B);
        assertTrue(hasBAsResult, "B doit être utilisé directement comme variable résultat");

        // Vérifier qu'il y a bien une seule variable anonyme (T1 = 2)
        long anonymousCount = variables.stream()
                .filter(v -> !v.isNamed())
                .count();
        assertEquals(1, anonymousCount, "Il doit y avoir une seule variable anonyme (pour la constante 2)");

        // Vérifier qu'on a exactement deux contraintes (A + T1 = B, T1 = 2)
        assertEquals(1, problem.constraints().size(), "Il doit y avoir exactement 2 contraintes");

        // Vérifier que la constante T1 est bien initialisée à 2
        boolean hasT1Correct = variables.stream()
                .anyMatch(v -> !v.isNamed() && v.getMin() == 2 && v.getMax() == 2);
        assertTrue(hasT1Correct, "La variable anonyme doit représenter la constante 2");
    }

    @Test
    public void testDomain() {
        ISolver solver = new Solver();
        solver.newVar("X", 0, 9);
        solver.newVar("Y", 100, 109);
        assertEquals(100, solver.solve());
    }

    @Test
    public void testDomainEmpty() {
        ISolver solver = new Solver();
        solver.newVar("X", 20, 10);
        assertEquals(0, solver.solve());
    }

    @Test
    public void testConstraintAdd() {
        ISolver solver = new Solver();
        var a = solver.newVar("a", 0, 9);
        var b = solver.newVar("b", 0, 9);
        var aPlusB = solver.expression(a, "+", b);
        solver.addRelation(aPlusB, "=", 5);// A+B=5
        assertEquals(6, solver.solve());
    }

    @Test
    public void testConstraintSub() {
        ISolver solver = new Solver();
        var a = solver.newVar("a", 0, 9);
        var b = solver.newVar("b", 0, 9);
        solver.addRelation(solver.expression(a, "-", b), "=", 5);// 5=A-B
        assertEquals(5, solver.solve());
    }

    @Test
    public void testConstraintMul() {
        ISolver solver = new Solver();
        var a = solver.newVar("a", 0, 9);
        var b = solver.newVar("b", 0, 9);
        solver.addRelation(a, "=", solver.expression(b, "*", 2));// A=B*2
        assertEquals(5, solver.solve());
    }

    @Test
    public void testConstraintMul2025() {
        ISolver solver = new Solver();
        var a = solver.newVar("a", 0, 2025);
        solver.addRelation(solver.expression(a, "*", a), "=", 2025);// 2025=A*A
        assertEquals(1, solver.solve());
    }

    @Test
    public void testConstraintDiv() {
        ISolver solver = new Solver();
        var a = solver.newVar("a", 0, 99);
        var b = solver.newVar("b", 0, 9);
        solver.addRelation(a, "=", solver.expression(b, "/", 2));// A=B/2
        assertEquals(10, solver.solve());
    }

    @Test
    public void testConstraintEq() {
        ISolver solver = new Solver();
        var a = solver.newVar("a", 0, 5);
        var b = solver.newVar("b", 4, 9);
        solver.addRelation(a, "=", b);
        assertEquals(2, solver.solve());
    }

    @Test
    public void testConstraintDiff() {
        ISolver solver = new Solver();
        var a = solver.newVar("A", 0, 9);
        solver.addRelation(a, "<>", 5);
        assertEquals(9, solver.solve());
    }

    @Test
    public void testConstraintGreater() {
        ISolver solver = new Solver();
        var a = solver.newVar("A", 0, 9);
        solver.addRelation(a, ">", 5);
        assertEquals(4, solver.solve());
    }

    @Test
    public void testConstraintGreaterEqual() {
        ISolver solver = new Solver();
        var a = solver.newVar("A", 0, 9);
        solver.addRelation(a, ">=", 5);
        assertEquals(5, solver.solve());
    }

    @Test
    public void testConstraintLess() {
        ISolver solver = new Solver();
        var a = solver.newVar("A", 0, 9);
        solver.addRelation(a, "<", 3);
        assertEquals(3, solver.solve());
    }

    @Test
    public void testConstraintLessEqual() {
        ISolver solver = new Solver();
        var a = solver.newVar("A", 0, 9);
        solver.addRelation(a, "<=", 6);
        assertEquals(7, solver.solve());
    }

    @Test
    public void testABC() {
        // résoudre AB + BA = CBC
        ISolver solver = new Solver();
        var a = solver.newVar("A", 1, 9);
        var b = solver.newVar("B", 1, 9);
        var c = solver.newVar("C", 1, 9);
        var ab = solver.expression(a, "*", 10, "+", b);
        var ba = solver.expression(b, "*", 10, "+", a);
        var cbc = solver.expression(c, "*", 100, "+", b, "*", 10, "+", c);
        var abPlusBa = solver.expression(ab, "+", ba);
        solver.addRelation(abPlusBa, "=", cbc);
        assertEquals(1, solver.solve());
        assertEquals(6499207L, solver.getNodesCounter());


        solver.reduceAndCheckIntervalsStrategy();
        assertEquals(1, solver.solve());
        assertEquals(49964L, solver.getNodesCounter());

        solver.Alwaysreduce();
        assertEquals(1, solver.solve());
        assertEquals(19L, solver.getNodesCounter());
    }

}
