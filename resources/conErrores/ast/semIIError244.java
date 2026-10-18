///[Error:Caja|9]
// Creacion de arreglo con tipo base generico sin argumento - ln: 9
class Caja<T> {
}

class A1 {
    void m1()
    {
        var cs = new Caja[3];
    }
}

class Init{
    static void main()
    { }
}
