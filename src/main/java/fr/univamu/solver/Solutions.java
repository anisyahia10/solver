package fr.univamu.solver;

import java.util.ArrayList;
import java.util.List;

public class Solutions {

    public record affectation(String name,int value){}
    public record solutinpossible(List<affectation> solution){}
    private List<solutinpossible> allsolution = new ArrayList<>();


    public void affectsolution(List<Variable> var){

        List<affectation> affectationList = new ArrayList<>();


        for (Variable v : var){
            if (v.isNamed()){
                affectationList.add(new affectation(v.getName(),v.getFixedValue()));
            }

        }
        allsolution.add(new solutinpossible(affectationList));

    }


    public int count() {
        return allsolution.size();
    }




    public void affiche() {
        int num = 1;
        for (solutinpossible sol : allsolution) {
            System.out.println("Solution " + (num++) + " :");
            for (affectation a : sol.solution()) {
                System.out.println("  " + a.name() + " = " + a.value());
            }
            System.out.println();
        }
    }

    public void clear() {
        allsolution.clear();
    }


}
