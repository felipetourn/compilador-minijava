///[Error:identidad|13]
// Llamada a metodo generico con un argumento primitivo en la posicion del parametro de tipo - ln: 13
class Util {
    static <U> U identidad(U x)
    {
        return x;
    }
}

class B1 {
    void m1()
    {
        var x = Util.identidad(5);
    }
}

class Init{
    static void main()
    { }
}
