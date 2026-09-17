///[Error:;|4]
// Miembros: static en atributo, static en constructor, atributos multiples, visibilidad repetida
class Clase1 {
    static int a;
}

class Clase2 {
    public static Clase2() { }
}

class Clase3 {
    int a, b;
}

class Clase4 {
    private private int a;
}

class Clase5 {
    public private void m() { }
}

class Clase6 {
    void m() { };
    int a;
}

class Clase7 {
    int m()
}

class Clase8 {
    void m();
}
