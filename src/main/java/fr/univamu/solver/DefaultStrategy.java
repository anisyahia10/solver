package fr.univamu.solver;

public class DefaultStrategy implements IStrategy{


    Reducer reducer;
    Checker checker;
    public DefaultStrategy(Reducer reducer,Checker checker){

        this.reducer=reducer;
        this.checker=checker;
    }


    @Override
    public boolean before() {
        return true;
    }

    @Override
    public Variable chooseVariable() {
        Variable best = null;
        for (Variable v : checker.getProblem().variables()) {
            if (v.isOneValue()) continue;
            if (best == null) {
                best = v;
            } else if (v.getSize() < best.getSize()) {
                best = v;
            }
        }
        return best;
    }

    @Override
    public int step(Variable v) {
        int step = 1;
        if (v.getSize() > 1000) {
            if (v.getMin() < 0 && v.getMax() >= 0) {
                step = -v.getMin();
            } else {
                int mid = (v.getMin() + v.getMax()) / 2;
                step = (1 + mid - v.getMin());
            }
        }
        return step;
    }

    @Override
    public boolean check() {

        return checker.checkConstraints();
    }

    @Override
    public void backup() {

    }

    @Override
    public void restore() {

    }
}
