///[Error:Caja|15]
// Diamante como argumento de un metodo generico que no fija el parametro de tipo: ni el metodo ni el diamante tienen informacion - ln: 15
class Caja<T> { }

class Util {
    static <U> int contar(Caja<U> c)
    {
        return 1;
    }
}

class A1 {
    void m1()
    {
        int n = Util.contar(new Caja<>());
    }
}

class Init{
    static void main()
    { }
}
