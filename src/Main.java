import java.nio.file.Path;
/** Entry point: server by default, or Scanner menu with --console. */
public class Main {
    public static void main(String[] args) throws Exception {
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Asia/Kuala_Lumpur"));
        VendorService service=new VendorService(Path.of(System.getProperty("niaga.data","data")));
        if(args.length>0&&args[0].equals("--console"))new ConsoleMenu(service).run();
        else {
            boolean lan=false; int port=8080;
            for(String arg:args){if(arg.equals("--lan"))lan=true;else port=Integer.parseInt(arg);}
            new ApiServer(service).start(port,lan);
        }
    }
}
