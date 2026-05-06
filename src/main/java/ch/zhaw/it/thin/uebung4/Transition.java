package ch.zhaw.it.thin.uebung4;

import ch.zhaw.it.thin.uebung4.tm.TMUtil;

public class Transition {
    public int fromState;
    public int readSymbol;
    public int toState;
    public int writeSymbol;
    public int direction;

    public Transition(int fromState, int readSymbol, int toState, int writeSymbol, int direction) {
        this.fromState = fromState;
        this.readSymbol = readSymbol;
        this.toState = toState;
        this.writeSymbol = writeSymbol;
        this.direction = direction;
    }

    @Override
    public String toString() {
        return "δ(q" + fromState + ", " + TMUtil.symbolName(readSymbol) + ") = (q"
                + toState + ", " + TMUtil.symbolName(writeSymbol) + ", "
                + (direction == 1 ? "L" : "R") + ")";
    }
}