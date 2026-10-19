///[Error:envolver|17]
// Llamada a metodo generico: el destino fija el parametro de tipo y el argumento no conforma con el - ln: 17
class A1 { }

class Caja<T> { }

class Util {
    static <U> Caja<U> envolver(U x)
    {
        return new Caja<>();
    }
}

class B1 {
    void m1()
    {
        Caja<String> c = Util.envolver(new A1());
    }
}

class Init{
    static void main()
    { }
}
