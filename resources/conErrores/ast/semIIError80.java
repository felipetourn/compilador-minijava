///[Error:x|8]
// Un parametro de tipo no instanciado no permite seleccionar atributos - ln: 8
class Caja<T> {
    T contenido;

    void m1()
    {
        var y = contenido.x;
    }
}

class Init{
    static void main()
    { }
}
