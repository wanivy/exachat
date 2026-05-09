package pl.mqsla.mqaio.managers;

import pl.mqsla.mqaio.MainConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class FilterManager {

    private static FilterManager instance;

    private List<Pattern> compiledRegexPatterns = new ArrayList<>();

    private FilterManager() {
        reloadRegex();
    }

    public static FilterManager getInstance() {
        if (instance == null) instance = new FilterManager();
        return instance;
    }

    public void reloadRegex() {
        compiledRegexPatterns = new ArrayList<>();
        List<String> rawPatterns = MainConfig.getInstance().filterRegexPatterns();
        for (String raw : rawPatterns) {
            try {
                compiledRegexPatterns.add(Pattern.compile(raw, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE));
            } catch (PatternSyntaxException ignored) {}
        }
    }

    public boolean isEnabled() {
        return MainConfig.getInstance().filterEnabled();
    }

    public boolean isChatTarget() {
        return MainConfig.getInstance().filterTargetChat();
    }

    public boolean isAnvilTarget() {
        return MainConfig.getInstance().filterTargetAnvil();
    }

    public boolean isSignTarget() {
        return MainConfig.getInstance().filterTargetSigns();
    }

    public String findForbiddenSymbol(String input) {
        List<String> symbols = MainConfig.getInstance().filterForbiddenSymbols();
        for (String sym : symbols) {
            if (input.contains(sym)) return sym;
        }
        return null;
    }

    public boolean hasForbiddenSymbol(String input) {
        return findForbiddenSymbol(input) != null;
    }

    public boolean matchesRegex(String input) {
        for (Pattern pattern : compiledRegexPatterns) {
            if (pattern.matcher(input).find()) return true;
        }
        return false;
    }

    public String censorMessage(String input) {
        if (compiledRegexPatterns.isEmpty()) return input;
        String result = input;
        for (Pattern pattern : compiledRegexPatterns) {
            Matcher matcher = pattern.matcher(result);
            StringBuffer sb = new StringBuffer();
            while (matcher.find()) {
                String match = matcher.group();
                matcher.appendReplacement(sb, "*".repeat(match.length()));
            }
            matcher.appendTail(sb);
            result = sb.toString();
        }
        return result;
    }
}