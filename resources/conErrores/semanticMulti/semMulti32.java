///[Error:for|6][Error:for|7][Error:i|8]
// Errores en for y foreach: el ambito del for se cierra aunque falle y la variable se puede volver a declarar despues
class A1 {
    void m1(int[] arr)
    {
        for (var e : arr) { }
        for (int i = 0; i; i++) { }
        for (int i = 0; i < 2; i++) { int i = 1; }
        int i = 5;
    }
}

class Init{
    static void main()
    { }
}
