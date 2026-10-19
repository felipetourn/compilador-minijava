///[Error:Caja|12]
// Diamante con un argumento que no conforma con el tipo inferido del destino - ln: 12
class Caja<T> {
    Caja(T x)
    {
    }
}

class A1 {
    void m1()
    {
        Caja<String> c = new Caja<>(5);
    }
}

class Init{
    static void main()
    { }
}
