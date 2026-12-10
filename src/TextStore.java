import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
/** Stores one append-only event ledger; reports are separate text files. */
public class TextStore {
    final Path folder, ledger;
    TextStore(Path folder) throws IOException {this.folder=folder;Files.createDirectories(folder);ledger=folder.resolve("ledger.txt");if(!Files.exists(ledger))Files.createFile(ledger);}
    BufferedReader reader() throws IOException{return Files.newBufferedReader(ledger,StandardCharsets.UTF_8);}
    void append(String line) throws IOException{Files.writeString(ledger,line+"\n",StandardCharsets.UTF_8,StandardOpenOption.APPEND);}
    void report(String name,String content) throws IOException{Files.writeString(folder.resolve(name),content+"\n",StandardCharsets.UTF_8);}
    void aiLog(String text) throws IOException{Files.writeString(folder.resolve("ai_log.txt"),text+"\n",StandardCharsets.UTF_8,StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
}
