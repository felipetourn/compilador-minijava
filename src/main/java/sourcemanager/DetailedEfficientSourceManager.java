package sourcemanager;

import java.io.FileNotFoundException;

public class DetailedEfficientSourceManager extends EfficientSourceManager implements DetailedSourceManager {
    private int lineStart;
    private int nextLineStart;
    private int columnNumber;
    private boolean lineJustEnded = false;

    public DetailedEfficientSourceManager() {
        super();
        resetDetails();
    }

    @Override
    public void open(String filePath) throws FileNotFoundException {
        super.open(filePath);
        resetDetails();
    }

    private void resetDetails() {
        lineStart = 0;
        nextLineStart = 0;
        columnNumber = 0;
        lineJustEnded = false;
    }

    @Override
    public char getNextChar() {
        char c = super.getNextChar();

        if (lineJustEnded) {
            lineStart = nextLineStart;
            columnNumber = 0;
            lineJustEnded = false;
        }

        if (c == '\n') {
            lineJustEnded = true;
            nextLineStart = position;
        } else if (c != END_OF_FILE) {
            columnNumber++;
        }

        return c;
    }

    @Override
    public int getColumnNumber() {
        return columnNumber;
    }

    @Override
    public String getCurrentLineText() {
        int end;
        if (lineJustEnded) {
            end = nextLineStart - 1;
        } else {
            end = lineStart;
            while (end < content.length && content[end] != '\n') {
                end++;
            }
        }
        if (end < lineStart) {
            end = lineStart;
        }
        return new String(content, lineStart, end - lineStart);
    }
}
