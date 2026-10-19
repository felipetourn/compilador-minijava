///[Error:o|17]
// Diamante sin destino: se infiere desde el supertipo instanciado del argumento (Sub extiende Caja<String>) - ln: 17
class Caja<T> { }

class Sub extends Caja<String> { }

class Recibe<T> {
    Recibe(Caja<T> c)
    {
    }
}

class A1 {
    void m1()
    {
        var r = new Recibe<>(new Sub());
        Recibe<Object> o = r;
    }
}

class Init{
    static void main()
    { }
}
