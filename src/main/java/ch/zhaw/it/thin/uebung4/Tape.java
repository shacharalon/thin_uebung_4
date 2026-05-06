package ch.zhaw.it.thin.uebung4;

import ch.zhaw.it.thin.uebung4.tm.TMUtil;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Tape {
    private final Map<Integer, Character> cells = new HashMap<>();

    public char read(int pos) {
        return cells.getOrDefault(pos, TMUtil.BLANK);
    }

    public void write(int pos, char c) {
        if (c == TMUtil.BLANK) {
            cells.remove(pos);
        } else {
            cells.put(pos, c);
        }
    }

    public String nonBlankContent() {
        if (cells.isEmpty()) return "";

        int min = Collections.min(cells.keySet());
        int max = Collections.max(cells.keySet());

        StringBuilder sb = new StringBuilder();
        for (int i = min; i <= max; i++) {
            sb.append(read(i));
        }

        int start = 0;
        int end = sb.length() - 1;

        while (start <= end && sb.charAt(start) == TMUtil.BLANK) start++;
        while (end >= start && sb.charAt(end) == TMUtil.BLANK) end--;

        if (start > end) return "";
        return sb.substring(start, end + 1);
    }
}