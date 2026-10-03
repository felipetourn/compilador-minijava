///[SinErrores]
// Cada miembro de una clase: todas las formas de <MiembroSinVis> con visibilidad implicita y
// explicita, y los constructores al principio, en el medio y al final del cuerpo

class Caja<T> {
}

class Miembros {
    public static final <T> T primero(T[] datos) { }
    static <U> U segundo(U[] datos) { }
    private char[] cuarto = null;
    public final void quinto() { }
    final void sexto() { }
    private Caja<String> octavo;
    final static <V> Caja<V> noveno(V v) { }
    Miembros() { }
    int[] decimo(int a, char b, String c) { }
    public <W> W once(W w, Caja<W> c) { }
    private Miembros(int a) { }
    void doceno() { }
    public static void catorce() { }
    int uno = 0;
    int[] dos = null;
    private String[] tres;
}
