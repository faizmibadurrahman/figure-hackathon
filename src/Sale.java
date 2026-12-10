import java.time.LocalDate;
/** Revenue and historical cost of goods sold (COGS). */
public class Sale extends Transaction {
    final String productId;
    final int quantity;
    final long unitPrice, cost;
    Sale(String id, LocalDate date, String productId, int quantity, long unitPrice, long cost) {
        super(id,date,quantity*unitPrice); this.productId=productId; this.quantity=quantity; this.unitPrice=unitPrice; this.cost=cost;
    }
    public long cashImpact(){return amount;}
    public long profitImpact(){return amount-cost;}
    public String json(){return common("sale")+",\"productId\":"+Json.q(productId)+",\"quantity\":"+quantity+",\"unitPrice\":"+Money.rm(unitPrice)+",\"revenue\":"+Money.rm(amount)+",\"cost\":"+Money.rm(cost)+",\"grossProfit\":"+Money.rm(profitImpact())+"}";}
}
