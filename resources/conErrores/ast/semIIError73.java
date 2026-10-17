///[Error:Caja|12]
// En new Caja<String>(1) el parametro T se ve como String y int no conforma - ln: 12
class Caja<T> {
    Caja(T x)
    {
    }
}

class A1 {
    void m1()
    {
        var c = new Caja<String>(1);
    }
}

class Init{
    static void main()
    { }
}
