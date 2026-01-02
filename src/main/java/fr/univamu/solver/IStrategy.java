package fr.univamu.solver;

public interface IStrategy {
    boolean before();
    Variable chooseVariable();
    int step(Variable v);
    boolean check();
    void backup();
    void restore();
}
