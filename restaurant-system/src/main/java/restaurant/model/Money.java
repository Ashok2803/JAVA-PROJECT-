package restaurant.model;

/**
 * All amounts in the system are whole cents stored in a long. This avoids the
 * rounding errors of double arithmetic; this class only formats them.
 */
public final class Money {

    private Money() { }

    public static String format(long cents) {
        String sign = cents < 0 ? "-" : "";
        long abs = Math.abs(cents);
        return String.format("%s%d.%02d", sign, abs / 100, abs % 100);
    }
}
