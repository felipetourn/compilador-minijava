///[Error:Doble|14]
// Diamante sin destino: los argumentos del constructor exigen dos argumentos genericos distintos - ln: 14
class Caja<T> { }

class Doble<T> {
    Doble(Caja<T> a, Caja<T> b)
    {
    }
}

class A1 {
    void m1()
    {
        var d = new Doble<>(new Caja<String>(), new Caja<Object>());
    }
}

class Init{
    static void main()
    { }
}
