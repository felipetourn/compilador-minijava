///[Error:a|8]
// Genericos anidados invariantes: Caja<Caja<Object>> no conforma con Caja<Caja<String>> - ln: 8
class Caja<T> { }

class A1 {
    void m1()
    {
        Caja<Caja<String>> a = new Caja<Caja<Object>>();
    }
}

class Init{
    static void main()
    { }
}
