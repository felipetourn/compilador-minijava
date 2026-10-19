///[Error:o|10]
// Diamante cuyo tipo inferido no conforma con el destino de la declaracion - ln: 10
class Caja<T> { }

class Otra<T> { }

class A1 {
    void m1()
    {
        Otra<String> o = new Caja<>();
    }
}

class Init{
    static void main()
    { }
}
