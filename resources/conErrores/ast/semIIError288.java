///[Error:fabricar|13]
// Llamada a metodo generico sin informacion para inferir - ln: 13
class Util {
    static <U> U fabricar()
    {
        return null;
    }
}

class B1 {
    void m1()
    {
        var v = Util.fabricar();
    }
}

class Init{
    static void main()
    { }
}
