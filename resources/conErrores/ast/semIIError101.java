///[Error:[|6]
// Cada indexacion elimina una dimension: v[0] es int y no puede volver a indexarse - ln: 6
class A1 {
    void m1(int[] v)
    {
        var y = v[0][1];
    }
}

class Init{
    static void main()
    { }
}
