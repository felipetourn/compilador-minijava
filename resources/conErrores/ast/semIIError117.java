///[Error:T|6]
// El parametro de tipo de la clase no puede usarse en una creacion de arreglo dentro de un metodo static - ln: 6
class Caja<T> {
    static void m1()
    {
        var e = new T[10];
    }
}

class Init{
    static void main()
    { }
}
