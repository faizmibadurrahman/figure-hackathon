import java.util.Scanner;
import java.time.LocalDate;
/** Scanner text menu required by competition. Uses exactly the same Java service as the API. */
public class ConsoleMenu {
    private final VendorService service;
    private final Scanner scanner=new Scanner(System.in);
    ConsoleMenu(VendorService s){service=s;}
    private String ask(String label){System.out.print(label+": ");return scanner.nextLine();}
    private String date(){String d=ask("Date YYYY-MM-DD (blank=today)");return d.isBlank()?LocalDate.now().toString():d;}
    public void run(){
        while(true){System.out.println("\nFIGURE\n1 Add product\n2 Purchase stock\n3 Record sale\n4 Operating expense\n5 Add capital\n6 Inventory\n7 Transactions\n8 Profit report\n9 Dashboard\n10 Forecast\n11 AI advice\n0 Exit");
            if(!scanner.hasNextLine())return;String choice=ask("Choose");if(choice.equals("0"))return;
            try{String output;
                switch(choice){case "1":output=service.addProduct(ask("Product ID"),ask("Name"),ask("Low stock threshold"));break;
                case "2":output=service.purchase(date(),ask("Product ID"),ask("Quantity"),ask("Unit cost RM"),ask("Invoice reference"));break;
                case "3":output=service.sale(date(),ask("Product ID"),ask("Quantity"),ask("Unit selling price RM"));break;
                case "4":output=service.expense(date(),ask("Amount RM"),ask("Category"),ask("Description"),ask("Invoice reference"));break;
                case "5":output=service.capital(date(),ask("Capital RM"),ask("Note"));break;
                case "6":output=service.inventory();break;case "7":output=service.history("all");break;
                case "8":output=service.report(ask("daily/weekly/monthly"),date());break;case "9":output=service.dashboard();break;
                case "10":output=service.forecastReport();break;case "11":output=service.advice(ask("inspect/tips/predict"));break;
                default:output="Invalid menu choice.";}
                System.out.println(output);
            }catch(VendorException e){System.out.println(e.getClass().getSimpleName()+": "+e.getMessage());}
            catch(Exception e){System.out.println("Operation failed: "+e.getMessage());}
        }
    }
}
