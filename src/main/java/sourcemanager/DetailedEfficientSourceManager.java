package sourcemanager;

import java.io.IOException;

public class DetailedEfficientSourceManager extends EfficientSourceManager implements DetailedSourceManager {
    private final StringBuilder currentLine;
    private int columnNumber;
    private boolean lineJustEnded = false;

    public DetailedEfficientSourceManager() {
        super();
        currentLine = new StringBuilder();
        columnNumber = 0;
    }

    @Override
    public void open(String filePath) throws java.io.FileNotFoundException {
        super.open(filePath);
        currentLine.setLength(0);
        columnNumber = 0;
    }

    @Override
    public char getNextChar() throws IOException {
        char c = super.getNextChar();

        if (lineJustEnded) {
            currentLine.setLength(0);
            columnNumber = 0;
            lineJustEnded = false;
        }

        if (c == '\n') {
            lineJustEnded = true;
        } else if (c != END_OF_FILE) {
            currentLine.append(c);
            columnNumber++;
        }

        return c;
    }

    @Override
    public int getColumnNumber() {
        return columnNumber;
    }

    @Override
    public String getCurrentLineText() throws IOException {
        if (lineJustEnded) {
            return currentLine.toString();
        }
        StringBuilder full = new StringBuilder(currentLine);
        java.util.List<Integer> consumed = new java.util.ArrayList<>();

        int c = readRaw();
        while (c != -1 && c != '\n' && c != '\r') {
            full.append((char) c);
            consumed.add(c);
            c = readRaw();
        }

        if (c != -1) {
            consumed.add(c);
        }

        for (int ch : consumed) {
            pushBack(ch);
        }

        return full.toString();
    }
}
