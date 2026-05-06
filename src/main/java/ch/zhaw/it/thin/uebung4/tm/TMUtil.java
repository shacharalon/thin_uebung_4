package ch.zhaw.it.thin.uebung4.tm;

public class TMUtil {
    public static final char BLANK = '_';
    public static final int WINDOW = 15;

    public static int charToSymbolId(char c) {
        if (c == '0') return 1;
        if (c == '1') return 2;
        if (c == BLANK || c == ' ' || c == '␣') return 3;

        if (c >= 'A' && c <= 'Z') return 4 + (c - 'A');
        if (c >= 'a' && c <= 'z') return 4 + (c - 'a');

        throw new IllegalArgumentException("Unbekanntes Bandsymbol: '" + c + "'");
    }

    public static char symbolIdToChar(int id) {
        if (id == 1) return '0';
        if (id == 2) return '1';
        if (id == 3) return BLANK;

        int offset = id - 4;
        if (offset >= 0 && offset < 26) return (char) ('A' + offset);

        return '?';
    }

    public static String symbolName(int id) {
        if (id == 1) return "X1('0')";
        if (id == 2) return "X2('1')";
        if (id == 3) return "X3('_')";
        return "X" + id + "('" + symbolIdToChar(id) + "')";
    }

    public static String printableWord(String w) {
        if (w == null || w.isEmpty()) return "ε";
        return w;
    }
}