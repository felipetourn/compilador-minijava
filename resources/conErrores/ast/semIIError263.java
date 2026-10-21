///[Error:Caja|10]
// Diamante sin informacion para inferir: el destino no es supertipo de la clase creada - ln: 10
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
