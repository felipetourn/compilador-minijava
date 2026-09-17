///[SinErrores]
// Lambdas: todas las formas de parametro, cuerpo y posicion

class Lambdas {

    static void formasDeParametro() {
        var sinParams = () -> 0;
        var unoSinParen = x -> x;
        var unoConParen = (x) -> x;
        var dos = (a, b) -> a;
        var tres = (a, b, c) -> a;
        var muchos = (a, b, c, d, e, f) -> a;
    }

    static void cuerpos() {
        var literal = () -> 1;
        var cadena = () -> "texto";
        var nulo = () -> null;
        var aritmetico = (a, b) -> a + b * 2 - 1;
        var logico = (a, b) -> a && b || !a;
        var comparacion = (a, b) -> a >= b;
        var ternario = x -> x > 0 ? 1 : 0;
        var referencia = x -> x.campo;
        var llamada = x -> x.metodo();
        var arreglo = x -> x[0];
        var estatico = x -> Fabrica.crear();
        var creacion = x -> new Caja();
        var parentesis = x -> (x + 1);
        var asignacion = x -> x = 1;
    }

    static void anidadas() {
        var curry = x -> y -> x;
        var curryTriple = x -> y -> z -> x;
        var mixta = (a, b) -> c -> a;
        var enParentesis = (x -> x);
        var parentizadaDoble = ((a, b) -> a);
        var dentroDeTernario = flag ? x -> x : y -> y;
    }

    static void comoArgumento() {
        aplicar(x -> x);
        aplicar(() -> 0);
        aplicar((a, b) -> a);
        aplicar(x -> x, y -> y);
        aplicar((a, b) -> a, () -> 0, z -> z);
        this.lista.mapear(x -> x.valor);
        Fabrica.crear(x -> x).iniciar(y -> y);
    }

    static void enDeclaraciones() {
        var a = x -> x;
        int b;
        Funcion f = x -> x;
        Funcion[] fs = new Funcion[]{ x -> x, y -> y };
        campo = (a, b) -> a;
    }
}
