///[Error:=|7]
// Un parametro de tipo no instanciado no conforma con Object - ln: 7
class Caja<T> {
    T contenido;
    void m1(Object o)
    {
        o = contenido;
    }
}

class Init{
    static void main()
    { }
}
