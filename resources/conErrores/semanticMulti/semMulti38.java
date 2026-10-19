///[Error:s|31][Error:juntar|32][Error:identidad|33][Error:envolver|34][Error:t|36]
// Metodos genericos: tipo inferido que no conforma con el destino, igualdades distintas, argumento primitivo, argumento que no conforma con lo fijado por el destino y Object sin informacion
class A1 { }

class Caja<T> { }

class Util {
    static <U> U identidad(U x)
    {
        return x;
    }

    static <U> void juntar(Caja<U> a, Caja<U> b)
    {
    }

    static <U> Caja<U> envolver(U x)
    {
        return new Caja<>();
    }

    static <U> U fabricar()
    {
        return null;
    }
}

class B1 {
    void m1()
    {
        String s = Util.identidad(new A1());
        Util.juntar(new Caja<String>(), new Caja<A1>());
        var x = Util.identidad(5);
        Caja<String> c = Util.envolver(new A1());
        var v = Util.fabricar();
        String t = v;
        s = Util.identidad("ok");
    }
}

class Init{
    static void main()
    { }
}
