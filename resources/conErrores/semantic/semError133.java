///[Error:T|6]
// El parametro de tipo de un metodo no es visible en un atributo

class Util {
    <T> T m(T x) { }
    T campo;
}
