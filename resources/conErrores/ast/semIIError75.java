///[Error:T|6]
// El parametro de tipo de la clase no puede usarse en una creacion dentro de un metodo static - ln: 6
class Caja<T> {
    static void m1()
    {
        var x = new Caja<T>();
    }
}

class Init{
    static void main()
    { }
}
