///[Error:Caja|12]
// Diamante sin destino con un argumento primitivo en la posicion del parametro de tipo - ln: 12
class Caja<T> {
    Caja(T x)
    {
    }
}

class A1 {
    void m1()
    {
        var c = new Caja<>(5);
    }
}

class Init{
    static void main()
    { }
}
