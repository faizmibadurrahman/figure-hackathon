import java.time.LocalDate;
/** Owner contribution (modal) is cash, not revenue or profit. */
public class Capital extends Transaction {
    final String note;
    Capital(String id, LocalDate date,long amount,String note){super(id,date,amount);this.note=note;}
    public long cashImpact(){return amount;}
    public long profitImpact(){return 0;}
    public String json(){return common("capital")+",\"note\":"+Json.q(note)+"}";}
}
