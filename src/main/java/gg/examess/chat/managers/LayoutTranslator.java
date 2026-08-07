package gg.examess.chat.managers;

import gg.examess.chat.MainConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LayoutTranslator {

    public static void init() {}

    private static final Map<Character, Character> LAYOUT_MAP = buildMap();
    private static Map<Character, Character> buildMap() {
        Map<Character, Character> m = new HashMap<>();
        m.put('`', 'ё'); m.put('~', 'Ё');
        m.put('q', 'й'); m.put('Q', 'Й');
        m.put('w', 'ц'); m.put('W', 'Ц');
        m.put('e', 'у'); m.put('E', 'У');
        m.put('r', 'к'); m.put('R', 'К');
        m.put('t', 'е'); m.put('T', 'Е');
        m.put('y', 'н'); m.put('Y', 'Н');
        m.put('u', 'г'); m.put('U', 'Г');
        m.put('i', 'ш'); m.put('I', 'Ш');
        m.put('o', 'щ'); m.put('O', 'Щ');
        m.put('p', 'з'); m.put('P', 'З');
        m.put('[', 'х'); m.put('{', 'Х');
        m.put(']', 'ъ'); m.put('}', 'Ъ');
        m.put('a', 'ф'); m.put('A', 'Ф');
        m.put('s', 'ы'); m.put('S', 'Ы');
        m.put('d', 'в'); m.put('D', 'В');
        m.put('f', 'а'); m.put('F', 'А');
        m.put('g', 'п'); m.put('G', 'П');
        m.put('h', 'р'); m.put('H', 'Р');
        m.put('j', 'о'); m.put('J', 'О');
        m.put('k', 'л'); m.put('K', 'Л');
        m.put('l', 'д'); m.put('L', 'Д');
        m.put(';', 'ж'); m.put(':', 'Ж');
        m.put('\'', 'э'); m.put('"', 'Э');
        m.put('z', 'я'); m.put('Z', 'Я');
        m.put('x', 'ч'); m.put('X', 'Ч');
        m.put('c', 'с'); m.put('C', 'С');
        m.put('v', 'м'); m.put('V', 'М');
        m.put('b', 'и'); m.put('B', 'И');
        m.put('n', 'т'); m.put('N', 'Т');
        m.put('m', 'ь'); m.put('M', 'Ь');
        m.put(',', 'б'); m.put('<', 'Б');
        m.put('.', 'ю'); m.put('>', 'Ю');
        m.put('/', '.'); m.put('?', ',');
        m.put('&', '?'); m.put('^', ':');
        return m;
    }

    private static final Pattern URL_PATTERN = Pattern.compile(
            "(https?://\\S+|www\\.\\S+\\.\\S+)", Pattern.CASE_INSENSITIVE);

    private static boolean[] buildUrlMask(String input) {
        boolean[] mask = new boolean[input.length()];
        Matcher matcher = URL_PATTERN.matcher(input);
        while (matcher.find()) {
            for (int i = matcher.start(); i < matcher.end(); i++) {
                mask[i] = true;
            }
        }
        return mask;
    }

    public static boolean isWrongLayout(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        boolean[] urlMask = buildUrlMask(input);

        int matched = 0;
        int total = 0;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == ' ' || urlMask[i]) continue;
            total++;
            if (LAYOUT_MAP.containsKey(c)) {
                matched++;
            }
        }

        double percent = (double) matched / (double) total;
        return percent > MainConfig.getInstance().changePercent();
    }

    public static String translate(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        boolean[] urlMask = buildUrlMask(input);

        boolean flag = false;
        for (int i = 0; i < input.length(); i++) {
            if (!urlMask[i] && LAYOUT_MAP.containsKey(input.charAt(i))) {
                flag = true;
                break;
            }
        }

        if (!flag) {
            return input;
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (urlMask[i]) {
                result.append(c);
                continue;
            }
            Character mapped = LAYOUT_MAP.get(c);
            result.append(mapped != null ? mapped : c);
        }

        return result.toString();
    }
}
