///[SinErrores]
// Miembros: visibilidad implicita y explicita en atributos, metodos y constructores

interface Contrato<T> {
    void sinArgs();
    int conArgs(int a, boolean b);
    Persona conReferencia(Lista<Persona> l);
    int[] conArreglo(int[] a, Persona[][] b);
    T conGenerico(T t);
}

class Miembros<T> {

    int implicito;
    public int publico;
    private int privado;
    int[] arregloImplicito;
    public Persona refPublica;
    private Lista<Persona> genPrivada;
    public Caja<Lista<T>> anidadaPublica;
    private T genericoPrivado;
    private T[] arregloGenericoPrivado;

    int implicitoInit = 0;
    public boolean publicoInit = true;
    private char privadoInit = 'a';
    private Persona refInit = null;
    public int[] arregloInit = new int[]{ 1, 2 };
    private Lista<Persona> genInit = new Lista<>();

    Miembros() { }
    public Miembros(int a) { }
    private Miembros(char c, boolean b) { }
    public Miembros(Lista<Persona> l, T t, int[] a) { }

    void metodoImplicito() { }
    public void metodoPublico() { }
    private void metodoPrivado() { }
    int retornaInt() { }
    public Persona retornaRef() { }
    private int[] retornaArreglo() { }
    public Lista<Caja<T>> retornaGenerico() { }
    private T retornaParametro() { }
    private T[] retornaArregloGenerico() { }

    static void estaticoImplicito() { }
    public static void estaticoPublico() { }
    private static void estaticoPrivado() { }
    public static int estaticoConRetorno() { }
    private static Lista<Persona> estaticoGenerico(Persona a, Lista<Persona> b) { }

    void conArgumentos(int a, boolean b, char c, float d, double e) { }
    void conReferencias(Persona p, Lista<T> l, Caja<Lista<T>> c) { }
    void conArreglos(int[] a, Persona[][] b, T[] c, Lista<T>[] d) { }
    void unSoloArgumento(int a) { }
    void sinArgumentos() { }
}

class VaciaTotal { }

interface VaciaInterfaz { }

class Persona {
}

class Lista<T> {
}

class Caja<T> {
}
