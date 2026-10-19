///[Error:Doble|28][Error:Mixto|29][Error:Caja|30][Error:o|32][Error:Caja|33]
// Diamante con inferencia desde los argumentos: igualdades distintas, cota que no conforma con la igualdad, argumento primitivo, tipo inferido que no conforma y ternario con argumento incompatible
class Caja<T> {
    Caja(T x)
    {
    }

    Caja()
    {
    }
}

class Doble<T> {
    Doble(Caja<T> a, Caja<T> b)
    {
    }
}

class Mixto<T> {
    Mixto(T a, Caja<T> b)
    {
    }
}

class A1 {
    void m1(boolean b)
    {
        var d = new Doble<>(new Caja<String>(), new Caja<Object>());
        var m = new Mixto<>(new Object(), new Caja<String>());
        var p = new Caja<>(true);
        var c = new Caja<>("x");
        Caja<Object> o = c;
        Caja<String> t = b ? new Caja<>(1) : c;
        c = b ? new Caja<>() : c;
    }
}

class Init{
    static void main()
    { }
}
