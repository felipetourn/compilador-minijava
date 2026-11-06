///9991&9992&true&9993&9994&9995&9996&9997&exitosamente
// Ejecucion de metodos genericos: recursivo, sin parametros con argumento explicito (null), despacho dinamico de un generico redefinido y de uno declarado en interfaz, sobrecarga por aridad, generico que llama a generico y argumento de tipo anidado
class Caja<T> {
    T dato;

    Caja(T x)
    {
        dato = x;
    }
}

class Num {
    int v;

    Num(int x)
    {
        v = x;
    }
}

interface Id {
    <T> T id(T x);
}

class Impl implements Id {
    <T> T id(T x)
    {
        return x;
    }
}

class Aa {
    <T> T identidad(T x)
    {
        return x;
    }

    <T> T elegir(T x, T y)
    {
        return y;
    }

    <U> U reenviar(U x)
    {
        return identidad(x);
    }

    static <T> T fabricar()
    {
        return null;
    }

    static <T> T bajar(T x, int n)
    {
        return n == 0 ? x : Aa.bajar(x, n - 1);
    }
}

class Bb extends Aa {
    <U> U identidad(U x)
    {
        debugPrint(9991);
        return x;
    }
}

class Init{
    static void main()
    {
        Aa a = new Bb();
        Num n = a.identidad(new Num(9992));
        debugPrint(n.v);
        System.printBln(Aa.<Num>fabricar() == null);
        Id i = new Impl();
        debugPrint(i.<Num>id(new Num(9993)).v);
        debugPrint(new Aa().elegir(new Num(1), new Num(9994)).v);
        debugPrint(new Aa().reenviar(new Num(9995)).v);
        debugPrint(Aa.bajar(new Num(9996), 5).v);
        Caja<Num> c = new Aa().<Caja<Num>>identidad(new Caja<Num>(new Num(9997)));
        debugPrint(c.dato.v);
    }
}
