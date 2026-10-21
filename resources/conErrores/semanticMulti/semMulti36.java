///[Error:Simple|21][Error:Nada|22][Error:o|23][Error:Caja|24][Error:Caja|25]
// Diamante: clase no generica, clase no declarada, tipo inferido que no conforma, argumento incompatible con el tipo inferido y encadenado sin informacion para inferir
class Simple { }

class Caja<T> {
    Caja(T x)
    {
    }

    T obtener()
    {
        return null;
    }
}

class Otra<T> { }

class A1 {
    void m1()
    {
        var a = new Simple<>();
        var b = new Nada<>();
        Otra<String> o = new Caja<>("x");
        Caja<String> c = new Caja<>(5);
        String s = new Caja<>(null).obtener();
        c = new Caja<>("ok");
    }
}

class Init{
    static void main()
    { }
}
