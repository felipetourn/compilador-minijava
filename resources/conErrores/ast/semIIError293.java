///[Error:Caja|12]
// Diamante con un constructor privado de otra clase - ln: 12
class Caja<T> {
    private Caja(T x)
    {
    }
}

class Gamma {
    void m()
    {
        Caja<String> c = new Caja<>("x");
    }
}

class Init{
    static void main()
    { }
}
