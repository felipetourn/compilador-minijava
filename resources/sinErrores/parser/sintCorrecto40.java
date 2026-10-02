///[SinErrores]
// Interacciones entre logros: cada caso combina dos o mas features

class Interacciones<T> {

    // Atributo inicializado + generico anidado + diamante
    private Caja<Lista<T>> cache = new Caja<>();
    // Atributo inicializado + arreglo anidado + ternario
    public int[][] tabla = new int[][]{ { flag ? 1 : 2 }, { 3, 4, } };
    // Atributo inicializado + lambda
    private Funcion mapeo = x -> x;

    // Lambdas dentro de for
    static void lambdasEnFor() {
        for (var f = x -> x; flag; contador++) ;
        for (int i = 0; i < 10; i++) aplicar(y -> y);
        for (var x : lista) aplicar((a, b) -> a);
        for (Caja<Lista<T>> c : cajas) aplicar(z -> z.valor);
    }

    // Ternario combinado con todo
    static void ternarioCombinado() {
        var a = new int[]{ flag ? 1 : 2, otro ? 3 : 4 };
        var b = new int[][]{ { flag ? 1 : 2 } };
        var c = flag ? new Caja<>() : new Caja<Persona>();
        var d = flag ? x -> x : y -> y;
        var e = (flag ? a1 : b1).metodo();
        var f = arreglo[flag ? 0 : 1]++;
        aplicar(flag ? 1 : 2, otro ? 3 : 4);
        for (var i = flag ? 0 : 1; i < 3; i++) ;
    }

    // Postfijos sobre creaciones y cadenas
    static void postfijosCombinados() {
        new Caja<>().valor++;
        new int[]{1, 2}[0]++;
        Fabrica.crear().campo[0].interno--;
        (this.campo)++;
        this.cache.contenido[0].valor++;
    }

    // Genericidad anidada en toda posicion
    static Lista<Caja<Lista<Persona>>> genericidadCompleta(Caja<Lista<Persona>> a, Lista<Persona>[] b) {
        Caja<Lista<Caja<Persona>>> local = new Caja<Lista<Caja<Persona>>>();
        var diamante = new Caja<>();
        for (Lista<Caja<Persona>> x : cajas) ;
        return new Lista<Caja<Lista<Persona>>>();
    }

    // Visibilidad + static + generico + arreglo
    private static Lista<Persona>[] combinado(Persona[] a, Lista<Caja<Persona>> b, int[][] c) { }
    public static void otro(Funcion f, Caja<Lista<Persona>>[] g) { }

    // Declaraciones clasicas multiples con inicializadores complejos
    static void declaracionesComplejas() {
        int a = 1, b = metodo(), c = flag ? 2 : 3;
        Caja<Lista<T>> d = new Caja<>(), e = null, f = new Caja<Lista<T>>();
        int[] g = new int[]{1}, h, i = new int[2];
        Funcion j = x -> x, k = (p, q) -> p;
    }
}

class Lista<T> {
}

class Caja<T> {
}

class Persona {
}

class Funcion {
}
