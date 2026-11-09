package sourcemanager;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class EfficientSourceManager implements SourceManager {
    protected char[] content = new char[0];
    protected int position;
    private int lineNumber;
    private boolean endReached;

    public EfficientSourceManager() {
        lineNumber = 1;
        endReached = false;
    }

    @Override
    public void open(String filePath) throws FileNotFoundException {
        Path path = Path.of(filePath);
        byte[] bytes;
        try {
            bytes = Files.readAllBytes(path);
        } catch (IOException e) {
            throw new FileNotFoundException(filePath);
        }
        content = normalize(decode(bytes));
        reset();
    }

    private static String decode(byte[] bytes) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPLACE)
                    .onUnmappableCharacter(CodingErrorAction.REPLACE)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (java.nio.charset.CharacterCodingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static char[] normalize(String text) {
        if (text.indexOf('\r') < 0) {
            return text.toCharArray();
        }
        StringBuilder normalized = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\r') {
                normalized.append('\n');
                if (i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                    i++;
                }
            } else {
                normalized.append(c);
            }
        }
        return normalized.toString().toCharArray();
    }

    protected void reset() {
        position = 0;
        lineNumber = 1;
        endReached = false;
    }

    @Override
    public void close() {
        content = new char[0];
    }

    @Override
    public char getNextChar() {
        if (endReached) {
            return END_OF_FILE;
        }
        if (position >= content.length) {
            endReached = true;
            return END_OF_FILE;
        }
        char c = content[position++];
        if (c == '\n') {
            lineNumber++;
        }
        return c;
    }

    @Override
    public int getLineNumber() {
        return lineNumber;
    }
}
