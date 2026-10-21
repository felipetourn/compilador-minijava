///[Error:Caja|24]
// Diamante con destino Object: Object no es una instancia de Caja y no informa el argumento de tipo - ln: 24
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
        Object o = new Caja<>();
    }
}

class Init{
    static void main()
    { }
}
