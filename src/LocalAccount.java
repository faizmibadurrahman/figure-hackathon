import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;
/** One local vendor account. Password is salted and hashed; sessions expire on restart. */
public class LocalAccount {
    private final Path file;
    private String company, email, salt, hash;
    private final String[] sessions = new String[16];
    private int sessionCount;
    LocalAccount(Path folder) throws Exception {
        file=folder.resolve("account.txt");
        if(Files.exists(file)){
            String[] lines=Files.readString(file,StandardCharsets.UTF_8).split("\n",-1);
            if(lines.length<4)throw new java.io.IOException("Invalid account file");
            company=lines[0];email=lines[1];salt=lines[2];hash=lines[3];
        }
    }
    synchronized boolean exists(){return company!=null;}
    private static String random(int n){byte[] b=new byte[n];new SecureRandom().nextBytes(b);return Base64.getUrlEncoder().withoutPadding().encodeToString(b);}
    private static String digest(String password,String salt) throws Exception {
        PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),Base64.getUrlDecoder().decode(salt),120000,256);
        try{return Base64.getUrlEncoder().withoutPadding().encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());}finally{spec.clearPassword();}
    }
    private static void passwordCheck(String password) throws VendorException {if(password.length()<6||password.length()>128)throw new VendorException("Use a password of 6–128 characters.");}
    synchronized String register(String c,String e,String p) throws Exception {
        if(exists())throw new VendorException("An account already exists on this computer. Sign in instead.");
        c=VendorService.text(c,true);e=VendorService.text(e,true).toLowerCase(java.util.Locale.ROOT);passwordCheck(p);
        if(!e.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))throw new VendorException("Enter a valid email address.");
        String s=random(16),h=digest(p,s);
        Files.writeString(file,c+"\n"+e+"\n"+s+"\n"+h+"\n",StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW);
        company=c;email=e;salt=s;hash=h;return session();
    }
    synchronized String login(String e,String p) throws Exception {
        if(!exists()||p.length()>128||!email.equalsIgnoreCase(e.trim())||!MessageDigest.isEqual(hash.getBytes(StandardCharsets.UTF_8),digest(p,salt).getBytes(StandardCharsets.UTF_8)))throw new VendorException("Incorrect email or password.");
        return session();
    }
    // Independent browser sessions for the same local vendor account.
    private String session(){
        String token=random(32);
        if(sessionCount==sessions.length){for(int i=1;i<sessionCount;i++)sessions[i-1]=sessions[i];sessionCount--;}
        sessions[sessionCount++]=token;
        return "{\"token\":"+Json.q(token)+",\"user\":"+profile()+"}";
    }
    private int sessionIndex(String header){
        if(header==null)return -1;
        for(int i=0;i<sessionCount;i++)if(MessageDigest.isEqual(("Bearer "+sessions[i]).getBytes(StandardCharsets.UTF_8),header.getBytes(StandardCharsets.UTF_8)))return i;
        return -1;
    }
    synchronized boolean authorized(String header){return sessionIndex(header)>=0;}
    synchronized String profile(){return "{\"id\":\"local\",\"companyName\":"+Json.q(company)+",\"email\":"+Json.q(email)+"}";}
    synchronized void logout(String header){int index=sessionIndex(header);if(index<0)return;for(int i=index+1;i<sessionCount;i++)sessions[i-1]=sessions[i];sessions[--sessionCount]=null;}
}
