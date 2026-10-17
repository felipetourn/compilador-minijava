///[Error:toString|6]
// toString de un arreglo no recibe argumentos - ln: 6
class A1 {
    void m1(int[] v)
    {
        var s = v.toString(1);
    }
}

class Init{
    static void main()
    { }
}
