package ch.zhaw.it.thin.uebung4.machine;

import ch.zhaw.it.thin.uebung4.Transition;

import java.util.HashMap;
import java.util.Map;

public class Machine {
    private final Map<String, Transition> transitions = new HashMap<>();

    public Transition get(int state, int symbol) {
        return transitions.get(key(state, symbol));
    }

    public void add(Transition t) {
        transitions.put(key(t.fromState, t.readSymbol), t);
    }

    public boolean containsTransition(int state, int symbol) {
        return transitions.containsKey(key(state, symbol));
    }

    private static String key(int state, int symbol) {
        return state + ":" + symbol;
    }
}