///[Error:-|14]
// El parametro de una lambda pasada a un constructor generico toma el tipo instanciado (String) y no se puede restar - ln: 14
interface Fun<T> {
    T apply(T x);
}

class Caja<T> {
    Caja(Fun<T> f) { }
}

class A1 {
    void m1()
    {
        Caja<String> c = new Caja<String>(s -> s - 1);
    }
}

class Init{
    static void main()
    { }
}
