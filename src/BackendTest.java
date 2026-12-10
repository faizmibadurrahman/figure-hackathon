import java.nio.file.*;
import java.time.LocalDate;
/** Runs an isolated test suite without touching vendor data. */
public class BackendTest {
    static int passed;
    static void check(boolean condition,String label){if(!condition)throw new AssertionError(label);passed++;System.out.println("PASS "+label);}
    public static void main(String[] args) throws Exception {
        Path folder=Files.createTempDirectory("niaga-test-");VendorService s=new VendorService(folder);
        String d=LocalDate.now().minusDays(4).toString();
        s.addProduct("N1","Nasi Lemak","5");s.capital(d,"200","Opening capital");s.purchase(d,"N1","20","2.00","INV-1");s.sale(d,"N1","15","5.00");s.expense(d,"10","Transport","Fuel","INV-2");
        Summary sum=s.summary(LocalDate.parse(d),LocalDate.now());
        check(sum.revenue==7500,"Revenue RM75");check(sum.cogs==3000,"COGS RM30");check(sum.netProfit==3500,"Net profit RM35, no double counting");check(sum.cashChange==22500,"Cash RM225 including capital and purchases");check(s.inventory().contains("\"quantity\":5"),"Stock decremented");check(s.inventory().contains("\"lowStock\":true"),"Low stock alert");
        try{s.sale(d,"N1","6","5");throw new AssertionError();}catch(StockException e){check(true,"Insufficient stock exception");}
        try{s.expense(d,"-1","Fuel","Fuel","");throw new AssertionError();}catch(VendorException e){check(true,"Invalid amount exception");}
        try{s.addProduct("n1","duplicate","2");throw new AssertionError();}catch(VendorException e){check(true,"Duplicate product rejected");}
        s.purchase(d,"N1","5","4","INV-3");s.sale(d,"N1","2","6");check(s.history("sales").contains("\"cost\":6.00"),"Weighted-average cost");
        VendorService reloaded=new VendorService(folder);check(reloaded.inventory().equals(s.inventory()),"Inventory restored");check(reloaded.history("all").equals(s.history("all")),"All transactions restored");
        for(String p:new String[]{"daily","weekly","monthly"}){s.report(p,d);check(Files.exists(folder.resolve("report_"+p+"_"+d+".txt")),p+" report saved");}
        check(s.forecast().contains("\"available\":true"),"Forecast available");check(new VendorService(Files.createTempDirectory("niaga-empty-")).forecast().contains("false"),"No-data forecast guarded");
        check(Json.reply("{\"choices\":[{\"message\":{\"content\":\"Hello\\nWorld\\u0021\"}}]}").equals("Hello\nWorld!"),"AI JSON parsing");
        // Test missing-key fallback when shipped placeholder config is used.
        if(args.length==0){check(s.advice("inspect").contains("\"liveAI\":false"),"AI fallback");check(Files.exists(folder.resolve("ai_log.txt")),"AI log saved");}
        System.out.println("Passed "+passed+" checks.");
    }
}
