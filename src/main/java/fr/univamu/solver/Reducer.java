package fr.univamu.solver;

import java.util.LinkedList;
import java.util.Queue;
import java.util.function.Consumer;

public class Reducer {
    private final Problem problem;
    private boolean modified ;

    public Reducer(Problem problem) {
        this.problem = problem;
    }

    private void reduceAddConstraint(Constraint c) {
        modified = c.result().reduce(c.var1().add(c.var2())) || modified;
        modified = c.var1().reduce(c.result().sub(c.var2())) || modified;
        modified = c.var2().reduce(c.result().sub(c.var1())) || modified;
    }

    private void reduceMulConstraint(Constraint c) {
        for (int i = 0; i < 3; i++) {
            modified = c.result().reduce(c.var1().mul(c.var2())) || modified;
            modified = c.var2().reduce(c.result().inverseMul(c.var1())) || modified;
            modified = c.var1().reduce(c.result().inverseMul(c.var2())) || modified;
        }
    }

    private void reduceDiffConstraint(Constraint c) {
        Variable v1 = c.var1();
        Variable v2 = c.var2();

        if (v1 == null || v2 == null){

            System.out.println("v2.getMax()");
            System.out.println("v2.getMin()");
            return;
        }

        // Les deux valeurs fixées et égales  vide
        if (v1.isOneValue() && v2.isOneValue() && v1.getMin() == v2.getMin()) {
            v1.init(2,1);
            v2.init(4,2);
            modified = true;
            return;
        }
        // Si v1 est fixé et est dans l'intervalle de v2
        if (v1.isOneValue()) {
            int val = v1.getMin();
            if (v2.contains(val)) {
                if (val == v2.getMin()) v2.init(v2.getMin() + 1, v2.getMax());
                else if (val == v2.getMax()) v2.init(v2.getMin(), v2.getMax() - 1);

                modified = true;
            }
        }

        // Si v2 est fixé et est dans l'intervalle de v1
        if (v2.isOneValue()) {
            int val = v2.getMin();
            if (v1.contains(val)) {
                if (val == v1.getMin()) v1.init(v1.getMin() + 1, v1.getMax());
                else if (val == v1.getMax()) v1.init(v1.getMin(), v1.getMax() - 1);
                modified = true;
            }
        }
    }


    private void reduce(Constraint c) {
        switch (c.type()) {
            case ADD:
                reduceAddConstraint(c);
                break;
            case MUL:
                reduceMulConstraint(c);
                break;
            case DIFF:
                reduceDiffConstraint(c);
                break;
            default:
                break;
        }
    }


    public void reduce(boolean verbose) {


        if (verbose) {
            System.out.println("Variables before reduction:");
            problem.variables().forEach(System.out::println);
        }
        Queue<Constraint> toStudy = new LinkedList<>();

        // Observer pour chaque variable
        Consumer<Variable> observer = var -> {
            for (Constraint c : var.getConstraints()) {
                if (!toStudy.contains(c)) toStudy.add(c);
            }
        };

        for (Variable v : problem.variables()) {
            v.addObserver(observer);
        }

        // Initialisation : ajouter toutes les contraintes dans la file
        for (Constraint c : problem.constraints()) {
            toStudy.add(c);
        }

        // Traitement des contraintes impactées
        while (!toStudy.isEmpty()) {
            Constraint c = toStudy.poll();
            modified = false;
            reduce(c);


        }

        if (verbose) {
            System.out.println("Variables after reduction:");
            problem.variables().forEach(System.out::println);
        }
    }

}
