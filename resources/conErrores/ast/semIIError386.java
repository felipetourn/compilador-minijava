///[Error:o|9]
// Foreach sobre una interfaz que hereda MiniIterable sin argumento: el elemento conserva el parametro T y no conforma con Object - ln: 9
interface Serie extends MiniIterable {
}

class A1 {
    void m1(Serie s)
    {
        for (Object o : s) { }
    }
}

class Init{
    static void main()
    { }
}
