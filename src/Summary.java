import java.time.LocalDate;
/** A financial report for an inclusive date range. */
public class Summary {
    final LocalDate start,end;
    long revenue,cogs,operating,stockPurchases,capital,netProfit,cashChange,units,salesCount;
    Summary(LocalDate start,LocalDate end){this.start=start;this.end=end;}
    void add(Transaction t){
        netProfit+=t.profitImpact();cashChange+=t.cashImpact();
        if(t instanceof Sale){Sale s=(Sale)t;revenue+=s.amount;cogs+=s.cost;units+=s.quantity;salesCount++;}
        else if(t instanceof Expense){Expense e=(Expense)t;if(e.category.equals("stock"))stockPurchases+=e.amount;else operating+=e.amount;}
        else if(t instanceof Capital)capital+=t.amount;
    }
    String json(){return "{\"start\":"+Json.q(start.toString())+",\"end\":"+Json.q(end.toString())+",\"revenue\":"+Money.rm(revenue)+",\"costOfGoodsSold\":"+Money.rm(cogs)+",\"grossProfit\":"+Money.rm(revenue-cogs)+",\"operatingExpenses\":"+Money.rm(operating)+",\"stockPurchases\":"+Money.rm(stockPurchases)+",\"capitalAdded\":"+Money.rm(capital)+",\"netProfit\":"+Money.rm(netProfit)+",\"cashChange\":"+Money.rm(cashChange)+",\"unitsSold\":"+units+",\"salesCount\":"+salesCount+"}";}
}
