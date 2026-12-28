package net.scorevi.tacz_innovations_kbhelper.core;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Re-bases TaCZ property diagram rows so the base bar represents the non-addon gun total
 * (bare gun plus native attachments) and the delta represents only addon stat changes.
 */
public final class DiagramRebase {

    private static final Pattern DELTA_PATTERN = Pattern.compile("\\((\\+?)(-?)(\\d+(?:\\.\\d+)?)(%?)\\)");

    private DiagramRebase() {
    }

    public record Row(
            double defaultPercent,
            double modifierPercent,
            double modifier,
            String positivelyString,
            String negativeString,
            String defaultString) {
    }

    public record Result(
            double defaultPercent,
            double modifierPercent,
            double modifier,
            String positivelyString,
            String negativeString,
            String defaultString) {
    }

    public static Result rebase(Row clean, Row live, Double cleanModifierOverride) {
        if (clean == null || live == null) {
            return null;
        }
        double cleanModifier = cleanModifierOverride != null && Double.isFinite(cleanModifierOverride)
                ? cleanModifierOverride
                : clean.modifier();
        if (!isFinite(clean, live, cleanModifier)) {
            return null;
        }
        double delta = live.modifier() - cleanModifier;
        double cleanTotal = clamp01(clean.defaultPercent() + clean.modifierPercent());
        double liveTotal = clamp01(live.defaultPercent() + live.modifierPercent());
        double deltaPercent = liveTotal - cleanTotal;
        String template = delta >= 0.0 ? live.positivelyString() : live.negativeString();
        ParsedDelta parsed = parse(template);
        if (parsed == null) {
            return null;
        }
        double shownDelta = parsed.percent ? delta * 100.0 : delta;
        if (isDisplayZero(shownDelta, parsed.decimals)) {
            return new Result(cleanTotal, 0.0, 0.0,
                    live.positivelyString(), live.negativeString(), live.defaultString());
        }
        String replacedPositive = replaceDelta(live.positivelyString(), delta);
        String replacedNegative = replaceDelta(live.negativeString(), delta);
        if (replacedPositive == null || replacedNegative == null) {
            return null;
        }
        return new Result(cleanTotal, deltaPercent, delta,
                replacedPositive, replacedNegative, live.defaultString());
    }

    private static boolean isFinite(Row clean, Row live, double cleanModifier) {
        return Double.isFinite(clean.defaultPercent())
                && Double.isFinite(clean.modifierPercent())
                && Double.isFinite(live.defaultPercent())
                && Double.isFinite(live.modifierPercent())
                && Double.isFinite(live.modifier())
                && Double.isFinite(cleanModifier);
    }

    private static double clamp01(double value) {
        if (value <= 0.0) {
            return 0.0;
        }
        if (value >= 1.0) {
            return 1.0;
        }
        return value;
    }

    private static String replaceDelta(String template, double delta) {
        if (template == null) {
            return null;
        }
        Matcher matcher = DELTA_PATTERN.matcher(template);
        if (!matcher.find()) {
            return null;
        }
        ParsedDelta parsed = parseMatcher(matcher);
        if (parsed == null) {
            return null;
        }
        double shownDelta = parsed.percent ? delta * 100.0 : delta;
        String number = String.format(Locale.ROOT, "%." + parsed.decimals + "f", shownDelta);
        String sign = parsed.plusMarker && !number.startsWith("-") ? "+" : "";
        String replacement = "(" + sign + number + (parsed.percent ? "%" : "") + ")";
        return matcher.replaceFirst(Matcher.quoteReplacement(replacement));
    }

    private static ParsedDelta parse(String template) {
        if (template == null) {
            return null;
        }
        Matcher matcher = DELTA_PATTERN.matcher(template);
        if (!matcher.find()) {
            return null;
        }
        return parseMatcher(matcher);
    }

    private static ParsedDelta parseMatcher(Matcher matcher) {
        String number = matcher.group(3);
        int dot = number.indexOf('.');
        int decimals = dot < 0 ? 0 : number.length() - dot - 1;
        boolean percent = "%".equals(matcher.group(4));
        boolean plusMarker = "+".equals(matcher.group(1));
        return new ParsedDelta(decimals, percent, plusMarker);
    }

    private static boolean isDisplayZero(double value, int decimals) {
        double unit = Math.pow(10.0, -decimals);
        return Math.abs(value) < unit * 0.5;
    }

    private record ParsedDelta(int decimals, boolean percent, boolean plusMarker) {
    }
}
