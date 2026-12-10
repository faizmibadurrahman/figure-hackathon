/** Invalid business input. */
public class VendorException extends Exception {
    public VendorException(String message) { super(message); }
}
class StockException extends VendorException {
    public StockException(String message) { super(message); }
}
class AIServiceException extends Exception {
    public AIServiceException(String message) { super(message); }
}
