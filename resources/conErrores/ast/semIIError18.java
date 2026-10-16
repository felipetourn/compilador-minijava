///[Error:=|6]
// Los arreglos son invariantes: String[] no conforma con Object[] - ln: 6
class A1 {
    void m1(String[] a, Object[] b)
    {
        b = a;
    }
}

class Init{
    static void main()
    { }
}
