///[Error:T|6]
// El parametro de tipo de un metodo no es visible en un constructor

class Util {
    <T> void m(T x) { }
    Util(T x) { }
}
