import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
/** Local HTTP API, suitable for HTML/JS or React. Form input; JSON output. */
public class ApiServer {
    private final VendorService service;
    private final LocalAccount account;
    ApiServer(VendorService service) throws Exception {this.service=service;this.account=new LocalAccount(service.store.folder);
        if ("1".equals(System.getenv("FIGURE_PUBLIC_DEMO")) && !account.exists()) {
            account.register("Figure Demo", "demo@example.com", "FigureDemo2026");
            String d=LocalDate.now().toString();
            service.addProduct("N1","Nasi Lemak","5");
            service.capital(d,"200","Sample capital");
            service.purchase(d,"N1","20","2","DEMO-001");
            service.sale(d,"N1","15","5");
            service.expense(d,"10","Transport","Sample transport","DEMO-002");
        }
    }
    private boolean lan;
    private int port;
    public void start(int port) throws IOException {start(port,false);}
    public void start(int port,boolean lan) throws IOException {
        this.port=port;this.lan=lan;
        HttpServer server=HttpServer.create(new InetSocketAddress(lan?"0.0.0.0":"127.0.0.1",port),0);
        server.createContext("/api/",this::handle);server.createContext("/",x->{if(validHost(x))WebAssets.serve(x);else send(x,403,"{\"error\":\"Host not allowed\"}");});
        server.start();System.out.println("Figure: http://127.0.0.1:"+port);
        if(lan){System.out.println("LAN mode (trusted private Wi-Fi only). Phone URLs:");
            for(var nets=NetworkInterface.getNetworkInterfaces();nets.hasMoreElements();){var n=nets.nextElement();if(!n.isUp()||n.isLoopback())continue;for(var addresses=n.getInetAddresses();addresses.hasMoreElements();){var a=addresses.nextElement();if(a instanceof Inet4Address && a.isSiteLocalAddress())System.out.println("  http://"+a.getHostAddress()+":"+port);}}
        }
    }
    // Permit only local hostnames or literal addresses belonging to this computer.
    private boolean validHost(HttpExchange x){
        String host=x.getRequestHeaders().getFirst("Host");if(host==null)return false;
        String publicHost=System.getenv("RENDER_EXTERNAL_HOSTNAME");
        if ("1".equals(System.getenv("FIGURE_PUBLIC_DEMO")) && publicHost!=null && !publicHost.isBlank() && host.equalsIgnoreCase(publicHost)) return true;
        if(host.equals("localhost:"+port)||host.equals("127.0.0.1:"+port))return true;
        if(port==80&&(host.equals("localhost")||host.equals("127.0.0.1")))return true;
        if(!lan)return false;
        try{for(var nets=NetworkInterface.getNetworkInterfaces();nets.hasMoreElements();){var n=nets.nextElement();if(!n.isUp())continue;for(var addresses=n.getInetAddresses();addresses.hasMoreElements();){var a=addresses.nextElement();if(a instanceof Inet4Address&&a.isSiteLocalAddress()&&(host.equals(a.getHostAddress()+":"+port)||(port==80&&host.equals(a.getHostAddress()))))return true;}}}catch(SocketException ignored){}
        return false;
    }
    static String field(String raw,String key,String fallback) throws VendorException {
        if(raw==null)return fallback;
        try{for(String pair:raw.split("&")){int pos=pair.indexOf('=');if(pos>=0&&URLDecoder.decode(pair.substring(0,pos),StandardCharsets.UTF_8).equals(key))return URLDecoder.decode(pair.substring(pos+1),StandardCharsets.UTF_8);}}
        catch(IllegalArgumentException e){throw new VendorException("Invalid form encoding.");}return fallback;
    }
    static String f(String raw,String key) throws VendorException{return field(raw,key,"");}
    private void handle(HttpExchange x) throws IOException {
        String path=x.getRequestURI().getPath(),method=x.getRequestMethod();String result;int status=200;
        if(path.equals("/api/health")&&method.equals("GET")){send(x,200,"{\"status\":\"ok\"}");return;}
        if(!validHost(x)){send(x,403,"{\"error\":\"Host not allowed\"}");return;}
        String origin=x.getRequestHeaders().getFirst("Origin");
        if(origin!=null){
            boolean same=origin.equals("http://"+x.getRequestHeaders().getFirst("Host")) || ("1".equals(System.getenv("FIGURE_PUBLIC_DEMO")) && origin.equals("https://"+x.getRequestHeaders().getFirst("Host")));
            boolean localDev=!lan&&origin.matches("https?://(localhost|127\\.0\\.0\\.1)(:[0-9]+)?");
            if(!same&&!localDev){send(x,403,"{\"error\":\"Origin not allowed\"}");return;}
            x.getResponseHeaders().set("Access-Control-Allow-Origin",origin);x.getResponseHeaders().set("Vary","Origin");
        }
        x.getResponseHeaders().set("Access-Control-Allow-Methods","GET, POST, OPTIONS");x.getResponseHeaders().set("Access-Control-Allow-Headers","Content-Type, Authorization");
        if(method.equals("OPTIONS")){x.sendResponseHeaders(204,-1);x.close();return;}
        try{
            if(path.equals("/api/health")&&method.equals("GET")){send(x,200,"{\"status\":\"ok\"}");return;}
            if(path.equals("/api/auth/status")&&method.equals("GET")){send(x,200,"{\"registered\":"+account.exists()+"}");return;}
            if((path.equals("/api/auth/register")||path.equals("/api/auth/login"))&&method.equals("POST")){
                byte[] raw=x.getRequestBody().readNBytes(16385);if(raw.length>16384)throw new VendorException("Request too large.");String b=new String(raw,StandardCharsets.UTF_8);
                send(x,200,path.endsWith("register")?account.register(f(b,"companyName"),f(b,"email"),f(b,"password")):account.login(f(b,"email"),f(b,"password")));return;
            }
            if(!account.authorized(x.getRequestHeaders().getFirst("Authorization"))){send(x,401,"{\"error\":\"Sign in to continue.\"}");return;}
            if(path.equals("/api/auth/me")&&method.equals("GET")){send(x,200,account.profile());return;}
            if(path.equals("/api/auth/logout")&&method.equals("POST")){account.logout(x.getRequestHeaders().getFirst("Authorization"));send(x,200,"{\"ok\":true}");return;}
            if(path.equals("/api/export")&&method.equals("GET")){
                String q=x.getRequestURI().getRawQuery();String scope=field(q,"scope","all");String day=field(q,"date",LocalDate.now().toString());byte[] bytes=service.export(scope,day);
                x.getResponseHeaders().set("Content-Type","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");x.getResponseHeaders().set("Content-Disposition","attachment; filename=figure-"+scope+"-"+day+".xlsx");x.sendResponseHeaders(200,bytes.length);try(OutputStream out=x.getResponseBody()){out.write(bytes);}finally{x.close();}return;
            }
            if(method.equals("GET")){
                String q=x.getRequestURI().getRawQuery();
                switch(path){case "/api/health":result="{\"status\":\"ok\"}";break;case "/api/products":result=service.inventory();break;case "/api/sales":result=service.history("sales");break;case "/api/expenses":result=service.history("expenses");break;case "/api/capital":result=service.history("capital");break;case "/api/transactions":result=service.history("all");break;case "/api/dashboard":result=service.dashboard();break;case "/api/expense-summary":result=service.expenseSummary(field(q,"date",LocalDate.now().toString()));break;case "/api/profit":result=service.report(field(q,"period","daily"),field(q,"date",LocalDate.now().toString()));break;case "/api/forecast":result=service.forecastReport();break;default:status=404;result="{\"error\":\"Endpoint not found\"}";}
            }else if(method.equals("POST")){
                String ct=x.getRequestHeaders().getFirst("Content-Type");if(ct==null||!ct.toLowerCase().startsWith("application/x-www-form-urlencoded"))throw new VendorException("Use application/x-www-form-urlencoded.");
                byte[] bytes=x.getRequestBody().readNBytes(16385);if(bytes.length>16384)throw new VendorException("Request too large.");String b=new String(bytes,StandardCharsets.UTF_8);String d=field(b,"date",LocalDate.now().toString());status=201;
                switch(path){case "/api/products":result=service.addProduct(f(b,"id"),f(b,"name"),field(b,"lowStock","5"));break;
                    case "/api/purchases":result=service.purchase(d,f(b,"productId"),f(b,"quantity"),f(b,"unitCost"),f(b,"invoice"));break;
                    case "/api/sales":result=service.sale(d,f(b,"productId"),f(b,"quantity"),f(b,"unitPrice"));break;
                    case "/api/expenses":result=service.expense(d,f(b,"amount"),f(b,"category"),f(b,"description"),f(b,"invoice"));break;
                    case "/api/capital":result=service.capital(d,f(b,"amount"),f(b,"note"));break;
                    case "/api/ai":status=200;result=service.advice(field(b,"mode","inspect"),field(b,"question",""));break;
                    default:status=404;result="{\"error\":\"Endpoint not found\"}";}
            }else{status=405;result="{\"error\":\"Method not allowed\"}";}
        }catch(VendorException e){status=e instanceof StockException?409:400;result="{\"error\":"+Json.q(e.getMessage())+",\"type\":"+Json.q(e.getClass().getSimpleName())+"}";}
        catch(Exception e){status=500;result="{\"error\":\"Backend operation failed. Check server logs.\"}";System.err.println(e.getClass().getSimpleName()+": "+e.getMessage());}
        send(x,status,result);
    }
    private static void send(HttpExchange x,int status,String result) throws IOException {byte[] bytes=result.getBytes(StandardCharsets.UTF_8);x.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");x.getResponseHeaders().set("Cache-Control","no-store");x.sendResponseHeaders(status,bytes.length);try(OutputStream out=x.getResponseBody()){out.write(bytes);}finally{x.close();}}
}
