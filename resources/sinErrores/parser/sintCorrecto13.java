///[SinErrores]
// Caso integral: ejercita la gramática completa de MiniJava
// con todos los logros de Etapa 2 implementados.

interface Comparable {
    int comparar(Comparable otro);
    void mostrar();
}

interface Ordenable extends Comparable {
    boolean menorQue(Ordenable o);
}

class Caja<T> implements Comparable {

    // Atributos con visibilidad implicita, publica y privada
    int cantidad;
    public String etiqueta;
    private boolean activa;

    // Atributos inicializados
    private int contador = 0;
    private double factor = 1.5;
    private float margen = 0.25f;
    private char inicial = '\u0041';
    private Persona duenio = null;

    // Tipos genericos anidados
    T contenido;
    T[] elementos;
    Lista<T> lista;
    Caja<Lista<T>> anidada;
    Caja<Lista<Mapa<Persona>>> profunda;
    int[][] matriz;

    public Caja() {
        this.contador = 0;
    }

    private Caja(T inicial) {
        this.contenido = inicial;
    }

    public int comparar(Comparable otro) {
        if (this.cantidad >= 100) {
            return 1;
        } else {
            if (this.cantidad == 0)
                return 0;
            else
                return -1;
        }
    }

    public void mostrar() {
        var texto = "Caja: \u00d1and\u00fa";
        var vacio = "";
    }

    // Variables locales clasicas y con var
    static void declaraciones() {
        int a;
        int b = 1;
        int c, d, e;
        int f = 1, g = 2, h = 3;
        boolean flag = true;
        char letra = 'x';
        float peso = 2.5f;
        double altura = 1.75;
        int[] simple;
        int[][] doble = null;
        Persona p;
        Persona q = null;
        Lista<Persona> gente;
        Caja<Lista<T>> compleja = null;
        T generico;
        T[] genericos;
        var inferida = 42;
        var conTernario = a > b ? a : b;
    }

    // Creacion de arreglos e inicializacion
    static void arreglos() {
        var a = new int[3];
        var b = new int[3][4];
        var c = new int[]{1, 2, 3};
        var d = new int[]{};
        var e = new int[][]{};
        var f = new int[][][]{};
        var g = new Persona[]{null, null};
        var h = new int[]{1 + 2, 3 * 4};
        var i = new Caja<>();
        var j = new Caja<Persona>();
        var k = new Caja<Lista<T>>();
        matriz[0][1] = 5;
    }

    // Expresiones
    static void expresiones() {
        var suma = 1 + 2 - 3 * 4 / 5 % 6;
        var logica = true && false || !true;
        var comparacion = 1 < 2 && 3 > 4 || 5 <= 6 && 7 >= 8;
        var igualdad = 1 == 2 || 3 != 4;
        var unarios = -1 + +2 - -3;
        var negado = !flag;
        var parentesis = (1 + 2) * (3 - 4);
        var anidado = ((((1))));
        var literales = null;
        var cadena = "texto";
        var caracter = 'z';
        var booleanos = true;
        var encadenada = a = b = c;
        var ternario = a ? b : c;
        var ternarioAnidado = a ? b ? c : d : e;
        var mixto = (edad >= 18) ? true : false;
    }

    // Operadores postfijos
    static void postfijos() {
        contador++;
        contador--;
        this.contador++;
        elementos[0]--;
        var x = contador++;
        var y = contador-- + 1;
    }

    // Referencias encadenadas y llamadas
    static void referencias() {
        this.contenido = null;
        this.lista.agregar(null);
        this.elementos[0] = null;
        this.matriz[0][1] = 0;
        metodoLocal();
        metodoLocal(1, 2, 3);
        Fabrica.crear();
        Fabrica.crear(1);
        Fabrica.crear().iniciar();
        Fabrica.crear().campo.otro[0].metodo();
        this.lista.primero().siguiente().valor++;
    }

    // Lambdas
    static void lambdas() {
        var identidad = x -> x;
        var sinParams = () -> 0;
        var unParam = (a) -> a;
        var dosParams = (a, b) -> a + b;
        var tresParams = (a, b, c) -> a;
        var conTernario = x -> x > 0 ? 1 : 0;
        var anidada = x -> y -> x;
        aplicar(x -> x, y -> y);
    }

    // Estructuras de control
    static void control() {
        if (flag)
            contador++;

        if (flag) {
            contador++;
        }

        if (flag)
            contador++;
        else
            contador--;

        if (flag) {
            contador++;
        } else {
            contador--;
        }

        // Dangling else: el else cuelga del if interno
        if (a)
            if (b)
                contador++;
            else
                contador--;

        while (flag) {
            contador++;
        }

        while (flag)
            ;

        {
            {
                ;
            }
        }
    }

    // Fors
    static void fors() {
        for (;;) ;
        for (; flag;) ;
        for (;; contador++) ;
        for (var i = 0; i < 10; i++) ;
        for (int i = 0; i < 10; i++) ;
        for (int i; i < 10; i++) ;
        for (i = 0; i < 10; i++) ;
        for (Fabrica.crear(); flag; contador++) ;
        for (int x : elementos) ;
        for (Persona p : gente) ;
        for (T t : genericos) ;
        for (int[] fila : matriz) ;
        for (var i = 0; i < 10; i++) {
            contador++;
        }
    }

    // Returns
    int conRetorno() {
        return 1;
    }

    void sinRetorno() {
        return;
    }

    // Metodos estaticos con argumentos
    static void conArgumentos(int a, boolean b, char c, float d, double e) { }
    static void conReferencias(Persona p, Lista<T> l, Caja<Lista<T>> c) { }
    static void conArreglos(int[] a, Persona[][] b, T[] c) { }
    static void sinArgumentos() { }
    static int[] retornaArreglo() { }
    static Lista<Persona> retornaGenerico() { }
    private static T retornaParametro() { }
}

class Persona extends Caja {
    public Persona() { }
}

class VaciaSinNada {
}

class Lista<T> {
}

class Mapa<T> {
}
