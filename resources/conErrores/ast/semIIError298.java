///[Error:dato|10]
// Atributo privado de una clase generica accedido desde otra clase sobre una instancia parametrizada - ln: 10
class Caja<T> {
    private T dato;
}

class Gamma {
    String m(Caja<String> c)
    {
        return c.dato;
    }
}

class Init{
    static void main()
    { }
}
