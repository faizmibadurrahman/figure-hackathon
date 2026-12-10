import java.time.LocalDate;
/** Parent class: polymorphic cash and profit impact. */
public abstract class Transaction {
    final String id;
    final LocalDate date;
    final long amount;
    Transaction(String id, LocalDate date, long amount) { this.id=id; this.date=date; this.amount=amount; }
    public abstract long cashImpact();
    public abstract long profitImpact();
    public abstract String json();
    String common(String type) { return "{\"id\":"+Json.q(id)+",\"type\":"+Json.q(type)+",\"date\":"+Json.q(date.toString())+",\"amount\":"+Money.rm(amount); }
}
