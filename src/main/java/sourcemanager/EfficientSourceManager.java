package sourcemanager;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class EfficientSourceManager implements SourceManager {
    protected Reader reader;
    private int lineNumber;
    protected int pendingChar;
    private boolean endReached;
    protected java.util.ArrayDeque<Integer> pending = new java.util.ArrayDeque<>();

    public EfficientSourceManager() {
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
        if (reader != null) {
            reader.close();
        }
    }

    @Override
    public char getNextChar() throws IOException {
        if (endReached) {
            return END_OF_FILE;
        }

        int c = readRaw();

        switch (c) {
            case -1: {
                endReached = true;
                return END_OF_FILE;
            }
            case '\r': {
                int next = readRaw();
                if (next != '\n' && next != -1) {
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

    protected int readRaw() throws IOException {
        if (!pending.isEmpty()) {
            return pending.poll();
        }
        return reader.read();
    }

    protected void pushBack(int c) {
        pending.addLast(c);
    }

    @Override
    public int getLineNumber() {
        return lineNumber;
    }
}
