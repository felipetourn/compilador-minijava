///[Error:Caja|8]
// Provisorio (TODO diamante): el diamante se trata como argumento omitido - ln: 8
class Caja<T> { }

class A1 {
    void m1()
    {
        Caja<String> x = new Caja<>();
    }
}

class Init{
    static void main()
    { }
}
