///[Error:?|6]
// Ternario con ramas genericas anidadas de distinto argumento de tipo - ln: 6
class A1 {
    void m1(boolean cond)
    {
        Caja<Caja<String>> c = cond ? new Caja<Caja<String>>() : new Caja<Caja<Alfa>>();
    }
}

class Caja<T> {
}

class Alfa {
}

class Init{
    static void main()
    { }
}
