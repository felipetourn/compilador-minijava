///[Error:o|13]
// Diamante sin destino: se infiere String desde el argumento y Caja<String> no conforma con Caja<Object> - ln: 13
class Caja<T> {
    Caja(T x)
    {
    }
}

class A1 {
    void m1()
    {
        var c = new Caja<>("x");
        Caja<Object> o = c;
    }
}

class Init{
    static void main()
    { }
}
