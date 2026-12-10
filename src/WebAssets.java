import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.nio.file.*;
/** Same-origin static files, served by Java. No Node server is required. */
public class WebAssets {
    public static void serve(HttpExchange x) throws IOException {
        String path=x.getRequestURI().getPath();String filename;
        switch(path){case "/":case "/index.html":filename="index.html";break;case "/app.css":filename="app.css";break;case "/app.js":filename="app.js";break;default:x.sendResponseHeaders(404,-1);x.close();return;}
        if(!x.getRequestMethod().equals("GET")){x.sendResponseHeaders(405,-1);x.close();return;}
        byte[] b=Files.readAllBytes(Path.of("web",filename));
        x.getResponseHeaders().set("Content-Type",filename.endsWith(".html")?"text/html; charset=utf-8":filename.endsWith(".css")?"text/css; charset=utf-8":"application/javascript; charset=utf-8");
        x.getResponseHeaders().set("Cache-Control","no-store");x.getResponseHeaders().set("X-Content-Type-Options","nosniff");
        x.getResponseHeaders().set("Content-Security-Policy","default-src 'self'; style-src 'self' 'unsafe-inline'; script-src 'self'; img-src 'self' data:; connect-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'self'");
        x.sendResponseHeaders(200,b.length);try(OutputStream out=x.getResponseBody()){out.write(b);}finally{x.close();}
    }
}
