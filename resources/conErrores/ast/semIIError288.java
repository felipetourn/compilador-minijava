///[Error:s|14]
// Llamada a metodo generico sin informacion para inferir: queda Object - ln: 14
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
        String s = v;
    }
}

class Init{
    static void main()
    { }
}
