///[Error:fabricar|13]
// Llamada a metodo generico sin informacion usada como sentencia - ln: 13
class Util {
    static <U> U fabricar()
    {
        return null;
    }
}

class A1 {
    void m1()
    {
        Util.fabricar();
    }
}

class Init{
    static void main()
    { }
}
