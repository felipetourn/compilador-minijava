///[Error:Caja|24]
// Diamante sin argumentos inicializando una variable var: no hay destino ni argumentos para inferir - ln: 24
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
        var v = new Caja<>();
    }
}

class Init{
    static void main()
    { }
}
