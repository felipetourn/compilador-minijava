///[Error:T|6]
// Parametro de tipo repetido en un metodo generico

class Util {
    <T, U> void ok(T x, U y) { }
    <T, T> void m(T x) { }
}
