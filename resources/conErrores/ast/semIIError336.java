///[Error:Caja|24]
// Diamante con null como unico argumento: null no aporta informacion para inferir - ln: 24
class Caja<T> {
    T dato;

    Caja(T x)
    {
        dato = x;
    }

    Caja()
    {
    }

    T obtener()
    {
        return dato;
    }
}

class A1 {
    void m1()
    {
        Object o = new Caja<>(null);
    }
}

class Init{
    static void main()
    { }
}
