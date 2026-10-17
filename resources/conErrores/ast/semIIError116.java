///[Error:Caja|8]
// Si el tipo base es una clase generica no puede omitirse el argumento - ln: 8
class Caja<T> { }

class A1 {
    void m1()
    {
        var c = new Caja[10];
    }
}

class Init{
    static void main()
    { }
}
