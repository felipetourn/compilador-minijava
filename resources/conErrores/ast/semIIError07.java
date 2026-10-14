///[Error:T|6]
// Parametro de tipo T de la clase en una variable local de un metodo estatico - ln: 6
class A1<T> {
    static void m1()
    {
        T x;
    }
}

class Init{
    static void main()
    { }
}
