import java.math.BigDecimal;
import java.math.RoundingMode;
/** Money is stored as integer sen, avoiding floating-point rounding errors. */
public class Money {
    public static long parse(String text) throws VendorException {
        try {
            long cents = new BigDecimal(text).movePointRight(2).longValueExact();
            if (cents <= 0 || cents > 100_000_000L) throw new ArithmeticException();
            return cents;
        } catch (RuntimeException e) { throw new VendorException("Enter RM 0.01 to 1,000,000.00, with at most two decimals."); }
    }
    public static String rm(long cents) { return BigDecimal.valueOf(cents, 2).toPlainString(); }
    public static long allocation(long value, int sold, int stock) {
        return BigDecimal.valueOf(value).multiply(BigDecimal.valueOf(sold))
            .divide(BigDecimal.valueOf(stock), 0, RoundingMode.HALF_UP).longValueExact();
    }
}
