/** Inventory item with its remaining weighted-average acquisition value. */
public class Product {
    final String id, name;
    final int lowStock;
    int quantity;
    long value;
    Product(String id, String name, int lowStock) { this.id=id; this.name=name; this.lowStock=lowStock; }
    String json() { return "{\"id\":"+Json.q(id)+",\"name\":"+Json.q(name)+",\"quantity\":"+quantity+
        ",\"lowStockThreshold\":"+lowStock+",\"lowStock\":"+(quantity<=lowStock)+",\"stockValue\":"+Money.rm(value)+
        ",\"averageUnitCost\":"+Money.rm(quantity==0?0:Money.allocation(value,1,quantity))+"}"; }
}
