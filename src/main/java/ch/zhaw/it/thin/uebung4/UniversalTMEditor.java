package ch.zhaw.it.thin.uebung4;

import ch.zhaw.it.thin.uebung4.io.InputNormalizer;
import ch.zhaw.it.thin.uebung4.io.ParsedInput;
import ch.zhaw.it.thin.uebung4.machine.Machine;
import ch.zhaw.it.thin.uebung4.machine.MachineParser;
import ch.zhaw.it.thin.uebung4.tm.TMRunner;
import ch.zhaw.it.thin.uebung4.tm.TMUtil;

import java.util.Scanner;

public class UniversalTMEditor {

    private static final String T1 =
            "010010001010011000101010010110001001001010011000100010001010";

    private static final String T2 =
            "1010010100100110101000101001100010010100100110001010010100";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Universeller TM-Emulator");
        System.out.println("========================\n");

        System.out.println("TM wählen:");
        System.out.println("  1) T1 aus der Vorlesung");
        System.out.println("  2) T2 aus der Vorlesung");
        System.out.println("  3) Eigenen TM-Code eingeben");
        System.out.print("Auswahl: ");

        String tmChoice = sc.nextLine().trim();

        String rawCode;
        if (tmChoice.equals("1")) {
            rawCode = T1;
        } else if (tmChoice.equals("2")) {
            rawCode = T2;
        } else {
            System.out.print("TM-Code als Binärzeichenreihe, CodM111w oder Gödel-Codierung: ");
            rawCode = sc.nextLine().trim();
        }

        ParsedInput parsed = InputNormalizer.normalizeInput(rawCode);

        System.out.println();
        for (String note : parsed.notes) {
            System.out.println("[Info] " + note);
        }

        System.out.println("\nModus wählen:");
        System.out.println("  1) Step-Modus");
        System.out.println("  2) Laufmodus");
        System.out.print("Auswahl: ");

        boolean stepMode = sc.nextLine().trim().equals("1");

        String inputWord;
        if (parsed.hadEmbeddedInput) {
            System.out.println("\n[Info] Eingabe w wurde im Code erkannt: " + TMUtil.printableWord(parsed.embeddedInput));
            System.out.print("Andere Eingabe verwenden? Enter = nein, sonst neue Eingabe eingeben: ");
            String override = sc.nextLine().trim();
            inputWord = override.isEmpty() ? parsed.embeddedInput : override;
        } else {
            System.out.print("Eingabe w: ");
            inputWord = sc.nextLine().trim();
        }

        Machine machine = MachineParser.parseMachine(parsed.tmCode);

        System.out.println("\nErkannter TM-Code:");
        System.out.println(parsed.tmCode);
        System.out.println("Eingabe w:");
        System.out.println(TMUtil.printableWord(inputWord));
        System.out.println();

        new TMRunner().runMachine(machine, inputWord, stepMode, sc);
    }
}