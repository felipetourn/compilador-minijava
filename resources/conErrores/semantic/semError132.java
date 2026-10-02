///[Error:T|6]
// El parametro de tipo de un metodo no es visible en otro metodo

class Util {
    <T> void m(T x) { }
    void n(T x) { }
}
