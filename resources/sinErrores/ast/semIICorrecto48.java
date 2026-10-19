// Lambdas, genéricos, this, instanceof y new con diamante mezclados
interface Operacion<T> {
    T aplicar(T valor);
}

interface Filtro {
    boolean aceptar(Object x);
}

class Caja<T> {
    private T contenido;

    Caja() {
        this.contenido = null;
    }

    Caja(T valor) {
        this.contenido = valor;
    }

    public T get() {
        return this.contenido;
    }

    public void set(T valor) {
        this.contenido = valor;
    }

    public boolean esVacio() {
        return this.contenido == null;
    }

    public Caja<T> clonar() {
        return new Caja<T>(this.contenido);
    }
}

class Procesador {
    static <T> T transformar(T valor, Operacion<T> op) {
        return op.aplicar(valor);
    }

    static int contarCoincidientes(Object[] datos, Filtro f) {
        int n = 0;
        for (var i = 0; i < datos.length; i = i + 1) {
            var x = datos[i];
            if (x != null) {
                if (f.aceptar(x)) {
                    n = n + 1;
                }
            }
        }
        return n;
    }
}

class Main {
    static void ejecutar() {
        var caja = new Caja<String>("hola");
        var v = caja.get();

        Operacion<String> identidad = x -> x;

        var r1 = Procesador.transformar(v, identidad);
        var r2 = Procesador.transformar(r1, identidad);

        var datos = new Object[3];
        datos[0] = new Caja<String>("mundo");
        datos[1] = "texto";
        datos[2] = null;

        Filtro esString = x -> x instanceof String;
        int cuantas = Procesador.contarCoincidientes(datos, esString);
    }
}
