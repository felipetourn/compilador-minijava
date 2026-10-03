package sourcemanager;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class EfficientSourceManager implements SourceManager {
    protected Reader reader;
    private int lineNumber;
    private boolean endReached;
    protected final java.util.ArrayDeque<Integer> pending = new java.util.ArrayDeque<>();

    public EfficientSourceManager() {
        lineNumber = 1;
        endReached = false;
    }

    @Override
    public void open(String filePath) throws FileNotFoundException {
        closeQuietly();
        FileInputStream fileInputStream = new FileInputStream(filePath);
        InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream, StandardCharsets.UTF_8);
        reader = new BufferedReader(inputStreamReader);
        reset();
    }

    /** Devuelve el manejador al estado inicial para poder reabrir el mismo objeto. */
    protected void reset() {
        lineNumber = 1;
        endReached = false;
        pending.clear();
    }

    private void closeQuietly() {
        if (reader != null) {
            try {
                reader.close();
            } catch (IOException ignored) {
                // se estaba reemplazando el flujo: el error del anterior no importa
            }
            reader = null;
        }
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
            reader = null;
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
                // CRLF es un unico salto de linea; un CR suelto se normaliza a LF.
                // Hay que devolver el caracter que se leyo para no perderlo.
                int next = readRaw();
                if (next != '\n' && next != -1) {
                    pushBack(next);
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
