import java.time.LocalDate;
/** Operating expenses and stock purchases have different profit effects. */
public class Expense extends Transaction {
    final String category, description, invoice, productId;
    final int quantity;
    Expense(String id, LocalDate date, long amount, String category, String description, String invoice, String productId, int quantity){
        super(id,date,amount);this.category=category;this.description=description;this.invoice=invoice;this.productId=productId;this.quantity=quantity;
    }
    public long cashImpact(){return -amount;}
    public long profitImpact(){return category.equals("stock")?0:-amount;}
    public String json(){return common("expense")+",\"category\":"+Json.q(category)+",\"description\":"+Json.q(description)+",\"invoice\":"+Json.q(invoice)+",\"productId\":"+Json.q(productId)+",\"quantity\":"+quantity+"}";}
}
