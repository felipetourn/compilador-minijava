///[Error:i|6]
// Mediante Caja<String> el atributo T contenido se ve como String, que no conforma con int - ln: 6
class A1 {
    void m1(Caja<String> c)
    {
        int i = c.contenido;
    }
}

class Caja<T> {
    T contenido;
}

class Init{
    static void main()
    { }
}
