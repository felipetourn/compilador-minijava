///[Error:poner|6]
// Mediante Caja<String> el parametro T se ve como String y int no conforma - ln: 6
class A1 {
    void m1(Caja<String> c)
    {
        var b = c.poner(1);
    }
}

class Caja<T> {
    boolean poner(T x)
    {
        return true;
    }
}

class Init{
    static void main()
    { }
}
