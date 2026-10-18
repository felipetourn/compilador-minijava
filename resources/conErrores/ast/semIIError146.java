///[Error:for|6]
// Foreach sobre un arreglo: a diferencia de Java, los arreglos no conforman con MiniIterable - ln: 6
class A1 {
    void m1(int[] v)
    {
        for (int x : v) { }
    }
}

class Init{
    static void main()
    { }
}
