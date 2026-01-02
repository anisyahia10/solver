package fr.univamu.solver;



import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestChecker {




    @Test
    public void testCheckConstraintsWithChangedVariable() {
        ProblemBuilder builder = new ProblemBuilder();
        Variable A = builder.newVar("A", 1, 3);
        Variable B = builder.newVar("B", 5, 5);
        Variable C = builder.newVar("C", 7, 10);

        // A + B = C
        builder.expression(A, "+", B, "=", C);

        Problem problem = builder.builder();
        Checker checker = new Checker(problem);

        // Vérification globale (tout est cohérent)
        assertTrue(checker.checkConstraints(), "La contrainte A+B=C doit être vraie initialement");

        // Maintenant on modifie une seule variable
        A.init(10, 10); // rend la contrainte fausse (10 + 5 ≠ [7,10])

        // Vérifie uniquement les contraintes liées à A
        boolean ok = checker.checkConstraintsForVariable(A);
        assertFalse(ok, "La contrainte doit échouer après modification de A");

        System.out.println("Vérifications effectuées : " + checker.getCheckCounter());
    }


    @Test
    public void testCheckConstraints_Addition_PositiveCase() {
        // Construction du problème
        ProblemBuilder builder = new ProblemBuilder();
        Variable A = builder.newVar("A", 3, 3);
        Variable B = builder.newVar("B", 5, 5);
        Variable C = builder.newVar("C", 8, 8);

        // Contrainte : A + B = C
        builder.addRelation(builder.expression(A, "+", B), "=", C);

        Problem problem = builder.builder();
        Checker checker = new Checker(problem);

        // Ici 3 + 5 = 8 → contrainte vraie
        boolean result = checker.checkConstraints();

        System.out.println("Résultat du test positif (A+B=C) : " + result);
        assertTrue(result, "A+B=C devrait être vrai pour A=3, B=5, C=8");
    }

    @Test
    public void testCheckConstraints_Addition_NegativeCase() {
        // Construction du problème
        ProblemBuilder builder = new ProblemBuilder();
        Variable A = builder.newVar("A", 3, 3);
        Variable B = builder.newVar("B", 5, 5);
        Variable C = builder.newVar("C", 10, 10);

        // Contrainte : A + B = C
        builder.addRelation(builder.expression(A, "+", B), "=", C);

        Problem problem = builder.builder();
        Checker checker = new Checker(problem);

        // Ici 3 + 5 != 10
        boolean result = checker.checkConstraints();

        System.out.println("Résultat du test négatif (A+B=C) : " + result);
        assertFalse(result, "A+B=C devrait être faux pour A=3, B=5, C=10");
    }
}
