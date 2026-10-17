///[Error:[|6]
// El indice de un arreglo debe ser int - ln: 6
class A1 {
    void m1(int[] v)
    {
        var y = v[true];
    }
}

class Init{
    static void main()
    { }
}
