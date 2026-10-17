///[Error:toString|8]
// Un parametro de tipo no instanciado no garantiza los metodos de Object - ln: 8
class Caja<T> {
    T contenido;

    void m1()
    {
        var s = contenido.toString();
    }
}

class Init{
    static void main()
    { }
}
