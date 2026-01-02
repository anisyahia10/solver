package fr.univamu.solver;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ReducerTest {

    @Test
    public void testObserverPropagationForAddChain() {
        // Setup problem A -> B = A + 2 -> C = B + 4
        ProblemBuilder pb = new ProblemBuilder();
        Variable A = pb.newVar("A", 0, 100);
        Variable B = pb.newVar("B", 0, 100);
        Variable C = pb.newVar("C", 0, 200);

        pb.expression(A, "+", 2, "=", B);
        pb.expression(B, "+", 4, "=", C);

        Problem problem = pb.builder();
        Reducer reducer = new Reducer(problem);


        final int[] countA = {0};
        final int[] countB = {0};
        final int[] countC = {0};


        A.addObserver(v -> countA[0]++);
        B.addObserver(v -> countB[0]++);
        C.addObserver(v -> countC[0]++);


        A.init(5, 7);


        reducer.reduce(false);


        assertEquals(7, B.getMin(), "B.max doit etre 7 apres propagation");
        assertEquals(9, B.getMax(), "B.max doit etre 9 after propagation");

        assertEquals(11, C.getMin(), "C.min doit etre 11 aprs propagation");
        assertEquals(13, C.getMax(), "C.max doit etre 13 aprs propagation");


        assertTrue(countA[0] >= 1, "Observer de A ");
        assertTrue(countB[0] >= 1, "Observer de B ");
        assertTrue(countC[0] >= 1, "Observer de C ");
    }


    @Test
    public void testReduceDiffConstraint() {
        ProblemBuilder pb = new ProblemBuilder();

        // Cas 1 : X in [10,20], Y in [20,20]
        Variable X1 = pb.newVar("X1", 10, 20);
        Variable Y1 = pb.newVar("Y1", 20, 20);
        pb.addRelation(X1, "<>", Y1);

        // Cas 2 : X in [10,10], Y in [10,11]
        Variable X2 = pb.newVar("X2", 10, 10);
        Variable Y2 = pb.newVar("Y2", 10, 11);
        pb.addRelation(X2, "<>", Y2);

        // Cas 3 : X in [15,15], Y in [15,15]
        Variable X3 = pb.newVar("X3", 15, 15);
        Variable Y3 = pb.newVar("Y3", 15, 15);
        pb.addRelation(X3, "<>", Y3);

        Problem p = pb.builder();
        Reducer reducer = new Reducer(p);
        reducer.reduce(false);

        assertEquals(10, X1.getMin());
        assertEquals(19, X1.getMax());
        assertEquals(20, Y1.getMin());
        assertEquals(20, Y1.getMax());



        assertEquals(10, X2.getMin());
        assertEquals(10, X2.getMax());
        assertEquals(11, Y2.getMin());
        assertEquals(11, Y2.getMax());


        assertTrue(X3.isEmpty());
        assertTrue(Y3.isEmpty());
    }


    @Test
    public void testAddReductionContradiction() {
        ProblemBuilder pb = new ProblemBuilder();
        Variable A = pb.newVar("A", 0, 1000);
        Variable B = pb.newVar("B", 0, 1000);
        Variable C1 = pb.newConstant(1000);
        Variable C2 = pb.newConstant(2000);

        Variable S1 = pb.expression(A, "+", B);
        Variable S2 = pb.expression(A, "+", B);

        pb.addRelation(S1, "=", C1);
        pb.addRelation(S2, "=", C2);

        Problem p = pb.builder();
        Reducer reducer = new Reducer(p);
        reducer.reduce(false);

        System.out.println("A après réduction : " + A);
        System.out.println("B après réduction : " + B);
        System.out.println("S1 : " + S1);
        System.out.println("S2 : " + S2);

        assertTrue(A.isEmpty() || B.isEmpty(),
                "Les intervalles doivent être vides à cause de la contradiction (A+B=1000 et A+B=2000).");
    }


    @Test
    public void testMulReduction() {
        ProblemBuilder pb = new ProblemBuilder();
        Variable A = pb.newVar("A", 1, 10);
        Variable B = pb.newVar("B", 1, 10);
        Variable C = pb.newConstant(20);

        Variable M = pb.expression(A, "*", B);
        pb.addRelation(M, "=", C);

        Problem p = pb.builder();
        Reducer reducer = new Reducer(p);
        reducer.reduce(false);

        System.out.println("A après réduction : " + A);
        System.out.println("B après réduction : " + B);

        // On s'attend à ce que les intervalles soient réduits
        assertTrue(A.getMin() > 1 || A.getMax() < 10 ||
                        B.getMin() > 1 || B.getMax() < 10,
                "Les intervalles doivent être réduits par la contrainte multiplicative.");
    }


    @Test
    public void testAddReductionCoherente() {
        ProblemBuilder pb = new ProblemBuilder();

        // Variables A, B et C avec des intervalles larges
        Variable A = pb.newVar("A", 0, 100);
        Variable B = pb.newVar("B", 0, 100);
        Variable C = pb.newVar("C", 150, 200);

        // Contrainte : A + B = C
        Variable S = pb.expression(A, "+", B);
        pb.addRelation(S, "=", C);

        Problem p = pb.builder();
        Reducer reducer = new Reducer(p);

        // Avant réduction
        System.out.println("Avant réduction :");
        System.out.println("A : " + A);
        System.out.println("B : " + B);
        System.out.println("C : " + C);

        reducer.reduce(false);

        // Après réduction
        System.out.println("\nAprès réduction :");
        System.out.println("A : " + A);
        System.out.println("B : " + B);
        System.out.println("C : " + C);


        assertTrue(A.getMin() >= 50 && A.getMax() <= 100, "A devrait être réduit entre [50,100]");
        assertTrue(B.getMin() >= 50 && B.getMax() <= 100, "B devrait être réduit entre [50,100]");
        assertTrue(!A.isEmpty() && !B.isEmpty() && !C.isEmpty(), "Aucune variable ne doit être vide");
    }

}
