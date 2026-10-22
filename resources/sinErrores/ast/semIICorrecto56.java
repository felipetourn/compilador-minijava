// Foreach sobre una interfaz que hereda MiniIterable sin argumento: con var el elemento conserva el parametro T, igual que next()
interface Serie extends MiniIterable {
}

class A1 {
    void m1(Serie s)
    {
        for (var e : s) { }
        var x = s.next();
    }
}

class Init{
    static void main()
    { }
}
