import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;
/** Minimal XLSX writer using only the Java standard library, no spreadsheet framework. */
public class SpreadsheetExport {
    private final String[] names=new String[5];
    private final StringBuilder[] sheets=new StringBuilder[5];
    private int count;
    int sheet(String name){int n=count++;names[n]=name;sheets[n]=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?><worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");return n;}
    static String xml(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");}
    void row(int n,Object... cells){StringBuilder b=sheets[n];b.append("<row>");for(Object cell:cells){if(cell instanceof Number)b.append("<c><v>").append(cell).append("</v></c>");else b.append("<c t=\"inlineStr\"><is><t xml:space=\"preserve\">").append(xml(String.valueOf(cell))).append("</t></is></c>");}b.append("</row>");}
    private static void entry(ZipOutputStream z,String name,String data)throws IOException{z.putNextEntry(new ZipEntry(name));z.write(data.getBytes(StandardCharsets.UTF_8));z.closeEntry();}
    byte[] finish() throws IOException {
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        try(ZipOutputStream z=new ZipOutputStream(bytes)){
            String root="http://schemas.openxmlformats.org/";
            StringBuilder types=new StringBuilder("<Types xmlns=\""+root+"package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/><Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>");
            StringBuilder wb=new StringBuilder("<workbook xmlns=\""+root+"spreadsheetml/2006/main\" xmlns:r=\""+root+"officeDocument/2006/relationships\"><sheets>");
            StringBuilder rel=new StringBuilder("<Relationships xmlns=\""+root+"package/2006/relationships\">");
            for(int i=0;i<count;i++){int j=i+1;types.append("<Override PartName=\"/xl/worksheets/sheet"+j+".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");wb.append("<sheet name=\""+xml(names[i])+"\" sheetId=\""+j+"\" r:id=\"rId"+j+"\"/>");rel.append("<Relationship Id=\"rId"+j+"\" Type=\""+root+"officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet"+j+".xml\"/>");entry(z,"xl/worksheets/sheet"+j+".xml",sheets[i]+"</sheetData></worksheet>");}
            entry(z,"[Content_Types].xml",types+"</Types>");entry(z,"xl/workbook.xml",wb+"</sheets></workbook>");entry(z,"xl/_rels/workbook.xml.rels",rel+"</Relationships>");entry(z,"_rels/.rels","<Relationships xmlns=\""+root+"package/2006/relationships\"><Relationship Id=\"rId1\" Type=\""+root+"officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>");
        }return bytes.toByteArray();
    }
    static java.math.BigDecimal rm(long cents){return java.math.BigDecimal.valueOf(cents,2);}
}
