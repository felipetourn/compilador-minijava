///[Error:v|6]
// new int[3][3] tiene tipo int[][] y no conforma con int[] - ln: 6
class A1 {
    void m1()
    {
        int[] v = new int[3][3];
    }
}

class Init{
    static void main()
    { }
}
