package ch.zhaw.it.thin.uebung4.tm;

import ch.zhaw.it.thin.uebung4.Tape;
import ch.zhaw.it.thin.uebung4.Transition;
import ch.zhaw.it.thin.uebung4.machine.Machine;

import java.util.Scanner;

public class TMRunner {

    public void runMachine(Machine machine, String inputWord, boolean stepMode, Scanner sc) {
        Tape tape = new Tape();

        for (int i = 0; i < inputWord.length(); i++) {
            tape.write(i, inputWord.charAt(i));
        }

        int state = 1;
        int head = 0;
        long steps = 0;

        if (stepMode) {
            System.out.println("Startkonfiguration:");
            printConfiguration(tape, state, head, steps);
            System.out.println();
        }

        while (true) {
            int symbolId = TMUtil.charToSymbolId(tape.read(head));
            Transition t = machine.get(state, symbolId);

            if (t == null) {
                System.out.println("HALT: keine definierte Transition für q"
                        + state + " und " + TMUtil.symbolName(symbolId) + ".");
                break;
            }

            if (stepMode) {
                System.out.println("Nächste Transition: " + t);
                System.out.print("Enter = Schritt ausführen, q = abbrechen: ");
                String cmd = sc.nextLine().trim();
                if (cmd.equalsIgnoreCase("q")) {
                    System.out.println("Step-Modus abgebrochen.");
                    break;
                }
            }

            tape.write(head, TMUtil.symbolIdToChar(t.writeSymbol));
            state = t.toState;
            head += (t.direction == 1) ? -1 : 1;
            steps++;

            if (stepMode) {
                printConfiguration(tape, state, head, steps);
                System.out.println();
            }

            if (state == 2) {
                System.out.println("HALT: akzeptierender Zustand q2 erreicht.");
                break;
            }

            if (steps > 1_000_000) {
                System.out.println("ABBRUCH: Mehr als 1'000'000 Schritte ausgeführt.");
                break;
            }
        }

        System.out.println();
        System.out.println("Endausgabe:");
        printConfiguration(tape, state, head, steps);
        System.out.println("Ergebnis: " + TMUtil.printableWord(tape.nonBlankContent()));
    }

    private void printConfiguration(Tape tape, int state, int head, long steps) {
        System.out.println("Aktueller Zustand: q" + state);
        System.out.println("Kopfposition: " + head);
        System.out.println("Berechnungsschritte: " + steps);

        int from = head - TMUtil.WINDOW;
        int to = head + TMUtil.WINDOW;

        StringBuilder indexes = new StringBuilder();
        StringBuilder cells = new StringBuilder();
        StringBuilder marker = new StringBuilder();

        for (int i = from; i <= to; i++) {
            indexes.append(String.format("%4d", i));
            cells.append(String.format("%4s", tape.read(i)));
            marker.append(i == head ? String.format("%4s", "^") : "    ");
        }

        System.out.println("Position:");
        System.out.println(indexes);
        System.out.println("Band:");
        System.out.println(cells);
        System.out.println("Kopf:");
        System.out.println(marker);
    }
}