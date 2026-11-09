///[Error:c|17]
// Supertipo minimo comun de genericos instanciados con distinto argumento: por invariancia es Object y no conforma con Caja<Alfa> - ln: 17
class Caja<T> { }

class Alfa { }

class Beta extends Alfa { }

class Util {
    static <T> T elegir(T a, T b)
    {
        return a;
    }

    void m()
    {
        Caja<Alfa> c = elegir(new Caja<Alfa>(), new Caja<Beta>());
    }
}

class Init{
    static void main()
    { }
}
