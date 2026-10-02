///[Error:m|12]
// Un metodo final heredado a traves de una clase intermedia sigue sin poder redefinirse

class Base {
    final void m() { }
}

class Media extends Base {
}

class Baja extends Media {
    void m() { }
}
