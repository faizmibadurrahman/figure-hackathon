/** Minimal JSON string escaping and extraction, without external libraries. */
public class Json {
    public static String q(String s){
        StringBuilder b=new StringBuilder("\"");
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            switch(c){case '"': b.append("\\\"");break;case '\\':b.append("\\\\");break;case '\n':b.append("\\n");break;case '\r':b.append("\\r");break;case '\t':b.append("\\t");break;default:if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}
        }return b.append('"').toString();
    }
    // Extract the content string from the provider's first message object.
    public static String reply(String s) throws AIServiceException {
        int choices=s.indexOf("\"choices\""); int message=choices<0?-1:s.indexOf("\"message\"",choices);
        int k=message<0?-1:s.indexOf("\"content\"",message);
        if(k<0)throw new AIServiceException("AI response has no message content.");
        int p=s.indexOf(':',k)+1;while(p<s.length()&&Character.isWhitespace(s.charAt(p)))p++;
        if(p>=s.length()||s.charAt(p++)!='"')throw new AIServiceException("AI response content is not text.");
        StringBuilder b=new StringBuilder();
        try{while(p<s.length()){
            char c=s.charAt(p++); if(c=='"'){if(b.toString().isBlank())break;return b.toString();}
            if(c=='\\'){c=s.charAt(p++);switch(c){case 'n':c='\n';break;case 'r':c='\r';break;case 't':c='\t';break;case 'b':c='\b';break;case 'f':c='\f';break;case 'u':c=(char)Integer.parseInt(s.substring(p,p+4),16);p+=4;break;default:break;}}
            b.append(c);
        }}catch(RuntimeException e){throw new AIServiceException("Invalid AI response.");}
        throw new AIServiceException("Empty or incomplete AI response.");
    }
}
