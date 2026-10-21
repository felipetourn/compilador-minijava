///[Error:Caja|24]
// Diamante sin argumentos usado como sentencia: no hay destino ni argumentos para inferir - ln: 24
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
        new Caja<>();
    }
}

class Init{
    static void main()
    { }
}
