import java.io.*;
import java.nio.charset.StandardCharsets;

public class EfficientSourceManager implements SourceManager {
    private Reader reader;
    private int lineNumber;
    private int pendingChar;
    private boolean endReached;

    public EfficientSourceManager(){
        lineNumber = 1;
        pendingChar = -1;
        endReached = false;
    }

    @Override
    public void open(String filePath) throws FileNotFoundException {
        FileInputStream fileInputStream = new FileInputStream(filePath);
        InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream, StandardCharsets.UTF_8);
        reader = new BufferedReader(inputStreamReader);
        lineNumber = 1;
        pendingChar = -1;
        endReached = false;
    }

    @Override
    public void close() throws IOException {
        if(reader != null){
            reader.close();
        }
    }

    @Override
    public char getNextChar() throws IOException {
        if (endReached){
            return END_OF_FILE;
        }

        int c = readRaw();

        switch (c) {
            case -1: {
                endReached=true;
                return END_OF_FILE;
            }
            case '\r': {
                int next = readRaw();
                if(next != '\n' && next != -1){
                    pendingChar = next;
                }
                lineNumber++;
                return '\n';
            }
            case '\n': {
                lineNumber++;
                return '\n';
            }
        }

        return (char) c;
    }

    private int readRaw() throws IOException {
        if (pendingChar != -1) {
            int c = pendingChar;
            pendingChar = -1;
            return c;
        }
        return reader.read();
    }

    @Override
    public int getLineNumber() {
        return lineNumber;
    }
}
