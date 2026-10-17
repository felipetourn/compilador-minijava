///[Error:return|8]
// Un parametro de tipo no instanciado no conforma con String - ln: 8
class Caja<T> {
    T contenido;

    String m1()
    {
        return contenido;
    }
}

class Init{
    static void main()
    { }
}
