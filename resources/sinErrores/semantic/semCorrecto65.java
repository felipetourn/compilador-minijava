///[SinErrores]
// Constructores: varias aridades, visibilidad explicita e implicita, parametro de tipo de la
// clase y metodos que conviven con los constructores

class Beta {
}

class Alfa {
    Alfa() { }
    Alfa(int a) { }
    Alfa(int a, int b) { }
    Alfa(int a, int b, int c) { }
    Alfa(String s, char c, boolean b, int n) { }

    void usar() { }
    void usar(int a) { }
    void usar(int a, int b) { }
}

class Caja<T> {
    T dato;

    Caja() { }

    public Caja(T inicial) { }

    private Caja(T[] varios, int n) { }

    static <U> Caja<U> de(U u) { return null; }
}
