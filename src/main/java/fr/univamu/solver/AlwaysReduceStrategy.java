package fr.univamu.solver;

public class AlwaysReduceStrategy extends ReduceAndCheckIntervalsStrategy {


    private final Backup backup;

    public AlwaysReduceStrategy(Reducer reducer,Checker checker) {
        super(reducer,checker);

        this.backup = new Backup(checker.getProblem());
    }


    @Override
    public boolean check() {



        if (checker.checkConstraints()) reducer.reduce(false);





        return checker.checkConstraints();
    }


    @Override
    public void backup() {
        backup.save();
    }

    @Override
    public void restore() {
        backup.restore();
    }
}
