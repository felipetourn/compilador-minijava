///[Error:n|6]
// Mediante Caja<String> el retorno T se ve como String, que no conforma con int - ln: 6
class A1 {
    void m1(Caja<String> c)
    {
        int n = c.sacar();
    }
}

class Caja<T> {
    T sacar()
    {
        return null;
    }
}

class Init{
    static void main()
    { }
}
