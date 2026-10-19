///[Error:s|15]
// Llamada a metodo generico: se infiere A1 desde el argumento y no conforma con el destino - ln: 15
class A1 { }

class Util {
    static <U> U identidad(U x)
    {
        return x;
    }
}

class B1 {
    void m1()
    {
        String s = Util.identidad(new A1());
    }
}

class Init{
    static void main()
    { }
}
