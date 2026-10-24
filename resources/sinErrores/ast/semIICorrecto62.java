// Metodo generico que retorna un generico anidado inferido desde el argumento y ternario con una rama generica anidada y otra null
class A1 {
    static <U> Caja<Caja<U>> envolver(U x)
    {
        return null;
    }

    void m1(boolean cond)
    {
        Caja<Caja<String>> c = envolver("a");
        var d = envolver(new A1());
        Caja<Caja<String>> e = cond ? new Caja<Caja<String>>() : null;
        Caja<Caja<String>> f = cond ? c : envolver("b");
    }
}

class Caja<T> {
}

class Init{
    static void main()
    { }
}
