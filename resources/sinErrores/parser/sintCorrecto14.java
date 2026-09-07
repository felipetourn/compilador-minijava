///[SinErrores]
interface Coleccion<T> {
    int tamanio();
    boolean vacia();
    T primero();
    void agregar(T elemento);
    T[] comoArreglo();
}

interface ColeccionOrdenada<T> extends Coleccion {
    T minimo();
    T maximo();
    Coleccion<T> ordenar();
}

class Nodo<T> {
    T valor;
    Nodo<T> siguiente;
    private Nodo<Lista<T>> agrupados;

    public Nodo(T v) {
        this.valor = v;
        this.siguiente = null;
    }

    T obtener() {
        return this.valor;
    }
}

class Lista<T> implements ColeccionOrdenada {
    private Nodo<T> cabeza = null;
    private int cantidad = 0;
    private boolean ordenada = false;

    public Lista() { }

    private Lista(Nodo<T> primero) {
        this.cabeza = primero;
        this.cantidad = 1;
    }

    int tamanio() { return this.cantidad; }
    boolean vacia() { return this.cantidad == 0; }
    T primero() { return this.cabeza.valor; }
    T minimo() { return null; }
    T maximo() { return null; }

    void agregar(T elemento) {
        var nuevo = new Nodo<T>(elemento);
        nuevo.siguiente = this.cabeza;
        this.cabeza = nuevo;
        this.cantidad++;
    }

    T[] comoArreglo() {
        var salida = new Nodo[this.cantidad];
        var actual = this.cabeza;
        for (var i = 0; i < this.cantidad; i++) {
            salida[i] = actual.valor;
            actual = actual.siguiente;
        }
        return null;
    }

    Coleccion<T> ordenar() {
        for (var i = 0; i < this.cantidad - 1; i++) {
            for (var j = i + 1; j < this.cantidad; j++) {
                if (this.cabeza.valor != null) {
                    var tmp = this.cabeza.valor;
                }
            }
        }
        this.ordenada = true;
        return this;
    }

    private static Lista<Persona> desdeArreglo(Persona[] datos) {
        var salida = new Lista<>();
        for (Persona p : datos) {
            salida.agregar(p);
        }
        return salida;
    }
}

class Persona {
    private String nombre = "";
    private int edad = 0;
    private double altura = 1.70;
    private float peso = 70.5f;
    private char inicial = '\u0050';
    private boolean activo = true;
    private Persona[] contactos = new Persona[]{};
    private int[][] historial = new int[10][12];

    public Persona() { }

    public Persona(String n, int e) {
        this.nombre = n;
        this.edad = e;
    }

    boolean esMayor() {
        return this.edad >= 18 ? true : false;
    }

    int categoria() {
        if (this.edad < 13)
            return 0;
        else if (this.edad < 18)
            return 1;
        else if (this.edad < 65)
            return 2;
        else
            return 3;
    }

    void procesar() {
        var validador = p -> p != null;
        var comparador = (a, b) -> a;
        var generador = () -> new Persona();
        var complejo = x -> x > 0 ? x : 0 - x;

        var suma = 0;
        var i = 0;
        while (i < 10) {
            suma = suma + this.historial[i][0];
            i++;
        }

        for (int k = 0, m = 1; k < 10; k++) {
            this.historial[k][0] = k * m;
        }

        for (Persona c : this.contactos) {
            c.edad++;
        }

        Fabrica.registrar(this);
        Fabrica.crear().procesar();
        Fabrica.crear().contactos[0].nombre = "x";
    }
}

class Fabrica {
    static Persona crear() { return new Persona(); }
    static void registrar(Persona p) { }
    static Lista<Persona> todas() { return new Lista<>(); }
}