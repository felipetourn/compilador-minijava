///[Error:=|6]
// Los argumentos genericos son invariantes: Caja<String> no conforma con Caja<Object> - ln: 6
class A1 {
    void m1(Caja<String> s, Caja<Object> o)
    {
        o = s;
    }
}

class Caja<T> {
}

class Init{
    static void main()
    { }
}
