package ch.zhaw.it.thin.uebung4.machine;

import ch.zhaw.it.thin.uebung4.tm.TMUtil;
import ch.zhaw.it.thin.uebung4.Transition;

public class MachineParser {

    public static Machine parseMachine(String code) {
        if (code == null || code.isEmpty()) {
            throw new IllegalArgumentException("TM-Code ist leer.");
        }

        if (!code.matches("[01]+")) {
            throw new IllegalArgumentException("TM-Code darf nur 0 und 1 enthalten.");
        }

        Machine machine = new Machine();
        String[] transitionCodes = code.split("11", -1);

        for (String tc : transitionCodes) {
            if (tc.isEmpty()) {
                throw new IllegalArgumentException("Leere Transition gefunden.");
            }

            int[] blocks = parseFiveZeroBlocks(tc);

            Transition t = new Transition(
                    blocks[0],
                    blocks[1],
                    blocks[2],
                    blocks[3],
                    blocks[4]
            );

            if (t.direction != 1 && t.direction != 2) {
                throw new IllegalArgumentException("Ungültige Richtung: D" + t.direction);
            }

            if (machine.containsTransition(t.fromState, t.readSymbol)) {
                throw new IllegalArgumentException(
                        "Doppelte Transition für q" + t.fromState + " und " + TMUtil.symbolName(t.readSymbol));
            }

            machine.add(t);
        }

        return machine;
    }

    private static int[] parseFiveZeroBlocks(String transitionCode) {
        String[] parts = transitionCode.split("1", -1);

        if (parts.length != 5) {
            throw new IllegalArgumentException(
                    "Ungültige Transition: " + transitionCode + " (erwartet 5 Nullblöcke)");
        }

        int[] result = new int[5];
        for (int i = 0; i < 5; i++) {
            if (parts[i].isEmpty() || !parts[i].matches("0+")) {
                throw new IllegalArgumentException("Ungültiger Nullblock in Transition: " + transitionCode);
            }
            result[i] = parts[i].length();
        }

        return result;
    }
}