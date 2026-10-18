///[Error:->|6]
// Lambda como tamanio de una creacion de arreglo - ln: 6
class A1 {
    void m1()
    {
        int[] a = new int[() -> 1];
    }
}

class Init{
    static void main()
    { }
}
