///[Error:m|9]
// No se puede redefinir un metodo final

class Base {
    final void m() { }
}

class Derivada extends Base {
    void m() { }
}
