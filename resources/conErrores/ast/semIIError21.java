///[Error:=|7]
// Object no conforma con un parametro de tipo no instanciado - ln: 7
class Caja<T> {
    T contenido;
    void m1(Object o)
    {
        contenido = o;
    }
}

class Init{
    static void main()
    { }
}
