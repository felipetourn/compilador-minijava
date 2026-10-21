///[Error:[|6]
// El indice de un arreglo no puede ser float - ln: 6
class A1 {
    void m1(int[] a)
    {
        a[1.5f] = 2;
    }
}

class Init{
    static void main()
    { }
}
