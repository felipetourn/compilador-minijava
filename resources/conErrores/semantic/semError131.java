///[Error:U|8]
// Tipo generico no declarado dentro de un tipo anidado

class Caja<T> {
}

class Util {
    <T> void m(Caja<Caja<U>> x) { }
}
