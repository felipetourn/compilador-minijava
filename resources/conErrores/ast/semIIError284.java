///[Error:juntar|16]
// Llamada a metodo generico: los argumentos exigen dos tipos distintos para el mismo parametro de tipo - ln: 16
class A1 { }

class Caja<T> { }

class Util {
    static <U> void juntar(Caja<U> a, Caja<U> b)
    {
    }
}

class B1 {
    void m1()
    {
        Util.juntar(new Caja<String>(), new Caja<A1>());
    }
}

class Init{
    static void main()
    { }
}
