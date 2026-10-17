///[Error:c|6]
// Dentro de Caja<T>, this tiene tipo Caja<T>, que no conforma con Caja<String> - ln: 6
class Caja<T> {
    void m1()
    {
        Caja<String> c = this;
    }
}

class Init{
    static void main()
    { }
}
