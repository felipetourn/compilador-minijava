///[Error:Caja|12]
// Diamante en una rama de un ternario: recibe el destino de la declaracion y falla su argumento - ln: 12
class Caja<T> {
    Caja(T x)
    {
    }
}

class A1 {
    void m1(boolean b)
    {
        Caja<String> c = b ? new Caja<>(5) : null;
    }
}

class Init{
    static void main()
    { }
}
