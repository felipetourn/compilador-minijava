///[Error:Caja|8]
// Si la clase es generica no puede omitirse el argumento - ln: 8
class Caja<T> { }

class A1 {
    void m1()
    {
        var x = new Caja();
    }
}

class Init{
    static void main()
    { }
}
