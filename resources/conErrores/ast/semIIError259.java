///[Error:{|6]
// Elemento incompatible dentro de un inicializador anidado - ln: 6
class A1 {
    void m1()
    {
        int[][] m = new int[][]{ { 1, 2 }, { true } };
    }
}

class Init{
    static void main()
    { }
}
