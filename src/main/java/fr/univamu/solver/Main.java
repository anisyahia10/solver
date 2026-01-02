package fr.univamu.solver;

public class Main {
    public static void main(String[] args) {
        System.out.println("Solver!");

        Solver solver = new Solver();
        Variable v1 = solver.newVar("L",1,9);
        Variable v2 = solver.newVar("U",0,9);
        Variable v3 = solver.newVar("I",0,9);
        Variable v4 = solver.newVar("E",1,9);
        Variable v5 = solver.newVar("X",0,9);

        Variable L = solver.expression(v1,"*",100);
        Variable U = solver.expression(v2,"*",10);
        Variable I = solver.expression(v3,"*",1);
        Variable E =solver.expression(v4,"*",100);
        Variable X =solver.expression(v5,"*",1);


        Variable LUI =solver.expression(L,"+",U,"+",I);
        Variable somme1 =solver.expression(LUI,"*",6);
        Variable somme2 = solver.expression(E,"+",U,"+",X);
        solver.addRelation(somme1,"=",somme2);
        solver.addAllDiffRelation(v1,v2,v3,v4,v5);
        solver.reduceAndCheckIntervalsStrategy();

        try {
            solver.setVerbose(true);
            System.out.println(solver.solve());
            System.out.println(solver.getNodesCounter());

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        System.out.println("***********************************************************************************");
        System.out.println("***********************************************************************************");
        Solver s = new Solver();
        Variable A = s.newVar("A", 1, 3);
        Variable B = s.newVar("B", 1, 3);
        s.addRelation(A, "<", B);

        s.setVerbose(true);
        s.solve();

        System.out.println("Nombre de solutions : " + s.getSolutions().count());






    }
}