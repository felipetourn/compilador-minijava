///[Error:m|9]
// Un metodo generico final no puede redefinirse aunque la signatura coincida tras el renombre

class Base {
    final <T> T m(T x) { }
}

class Derivada extends Base {
    <U> U m(U x) { }
}
