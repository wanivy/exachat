package gg.examess.chat.managers;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class LayoutTranslator {

    public static void init() {}

    private static final Pattern CYRILLIC_PATTERN = Pattern.compile("[а-яёА-ЯЁ]");
    private static final Map<Character, Character> LAYOUT_MAP = buildMap();

    public static String translate(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            Character mapped = LAYOUT_MAP.get(c);
            sb.append(mapped != null ? mapped : c);
        }
        return sb.toString();
    }

    public static boolean shouldSuggestTranslation(String original) {
        if (CYRILLIC_PATTERN.matcher(original).find()) return false;
        String translated = translate(original);
        return !translated.equals(original) && CYRILLIC_PATTERN.matcher(translated).find();
    }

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
        return m;
    }
}