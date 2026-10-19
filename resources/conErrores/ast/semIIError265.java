///[Error:Caja|12]
// Diamante sin constructor con esa cantidad de parametros - ln: 12
class Caja<T> {
    Caja(T x)
    {
    }
}

class A1 {
    void m1()
    {
        Caja<String> c = new Caja<>();
    }
}

class Init{
    static void main()
    { }
}
