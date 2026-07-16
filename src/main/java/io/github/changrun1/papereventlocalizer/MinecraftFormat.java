package io.github.changrun1.papereventlocalizer;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class MinecraftFormat {
    private static final Pattern PLACEHOLDER = Pattern.compile("%(?:(\\d+)\\$)?s|%%");

    private MinecraftFormat() {
    }

    static String format(String pattern, List<String> arguments) {
        Matcher matcher = PLACEHOLDER.matcher(pattern);
        StringBuilder output = new StringBuilder();
        int cursor = 0;
        int sequentialIndex = 0;
        while (matcher.find()) {
            output.append(pattern, cursor, matcher.start());
            if ("%%".equals(matcher.group())) {
                output.append('%');
            } else {
                int index = matcher.group(1) == null
                        ? sequentialIndex++
                        : Integer.parseInt(matcher.group(1)) - 1;
                output.append(index >= 0 && index < arguments.size() ? arguments.get(index) : matcher.group());
            }
            cursor = matcher.end();
        }
        output.append(pattern, cursor, pattern.length());
        return output.toString();
    }
}
