package ch.zhaw.it.thin.uebung4.io;

import ch.zhaw.it.thin.uebung4.machine.MachineParser;
import ch.zhaw.it.thin.uebung4.SplitCandidate;

public class InputNormalizer {

    public static ParsedInput normalizeInput(String raw) {
        if (raw == null) throw new IllegalArgumentException("Leere Eingabe.");

        String s = raw.replaceAll("\\s+", "");
        if (s.isEmpty()) throw new IllegalArgumentException("Leere Eingabe.");

        if (!s.matches("[01]+")) {
            throw new IllegalArgumentException("Die Codierung darf nur aus 0 und 1 bestehen.");
        }

        ParsedInput result = new ParsedInput();

        if (s.startsWith("1")) {
            String withoutLeadingOne = s.substring(1);
            if (looksLikeMachineOrUniversalInput(withoutLeadingOne)) {
                s = withoutLeadingOne;
                result.notes.add("Führende 1 erkannt und entfernt (Gödel-/Zahl-Codierung).");
            }
        }

        SplitCandidate split = findBestUniversalSplit(s);
        if (split != null) {
            result.tmCode = split.tmCode;
            result.embeddedInput = split.inputWord;
            result.hadEmbeddedInput = true;
            result.notes.add("Universelle Eingabe CodM111w erkannt. TM-Code und Eingabe wurden automatisch getrennt.");
            return result;
        }

        result.tmCode = s;
        result.hadEmbeddedInput = false;
        result.notes.add("Reiner TM-Code erkannt. Eingabe w wird separat abgefragt.");
        return result;
    }

    private static boolean looksLikeMachineOrUniversalInput(String s) {
        try {
            MachineParser.parseMachine(s);
            return true;
        } catch (Exception ignored) {
            return findBestUniversalSplit(s) != null;
        }
    }

    private static SplitCandidate findBestUniversalSplit(String s) {
        for (int i = 0; i <= s.length() - 3; i++) {
            if (s.startsWith("111", i)) {
                String left = s.substring(0, i);
                String right = s.substring(i + 3);

                if (left.isEmpty()) continue;

                try {
                    MachineParser.parseMachine(left);
                    return new SplitCandidate(left, right);
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }
}