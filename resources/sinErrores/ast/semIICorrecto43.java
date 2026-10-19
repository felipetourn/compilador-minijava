// Metodos genericos E4: inferencia desde los argumentos (cota inferior, igualdad dentro de genericos y arreglos, desde un subtipo, varios parametros de tipo, la mas general de varias cotas), desde el destino (declaracion, asignacion, return y argumento) y sin informacion (Object); llamadas estaticas, de instancia, encadenadas con sustitucion del receptor y recursivas; lambdas y diamantes como argumento; parametro de tipo del metodo que oculta al de la clase; cuerpos con el parametro de tipo
interface Funcion<T> {
    T aplicar(T x);
}

class Caja<T> {
    T dato;

    T obtener()
    {
        return dato;
    }

    <U> Caja<U> mapear(Funcion<U> f, U inicial)
    {
        return new Caja<>();
    }

    <T> T ocultar(T x)
    {
        return x;
    }
}

class Sub extends Caja<String> { }

class A1 { }

class B1 extends A1 { }

class Util {
    static <U> U identidad(U x)
    {
        return x;
    }

    static <U> U fabricar()
    {
        return null;
    }

    static <U> Caja<U> vacia()
    {
        return new Caja<>();
    }

    static <U> Caja<U> copia(Caja<U> c)
    {
        return c;
    }

    static <U> U contenido(Caja<U> c)
    {
        return c.obtener();
    }

    static <U> U primero(U[] xs)
    {
        return xs[0];
    }

    static <A, B> B segundo(A a, B b)
    {
        return b;
    }

    static <U> U elegir(U a, U b)
    {
        return a;
    }

    static <U> U aplicar(Funcion<U> f, U x)
    {
        return f.aplicar(x);
    }

    static <U> int contar(Caja<U> c)
    {
        return 1;
    }

    static <U> U recursivo(U x)
    {
        return recursivo(x);
    }

    static <U> U[] repetir(U x)
    {
        U[] xs = new U[2];
        xs[0] = x;
        Caja<U> c = new Caja<U>();
        c.dato = x;
        return xs;
    }
}

class Uso {
    <U> U propio(U x)
    {
        return x;
    }

    Caja<String> devolver()
    {
        return Util.vacia();
    }

    void recibir(Caja<String> c)
    {
    }

    void m1(String[] textos, Sub sub)
    {
        String s = Util.identidad("a");
        s = Util.fabricar();
        Caja<String> c = Util.vacia();
        c = Util.vacia();
        recibir(Util.vacia());
        Caja<String> r = Util.copia(new Caja<>());
        s = Util.contenido(c);
        s = Util.contenido(sub);
        s = Util.primero(textos);
        s = Util.segundo(c, "b");
        A1 a = Util.elegir(new B1(), new A1());
        Object o = Util.fabricar();
        var v = Util.fabricar();
        s = Util.aplicar(x -> x, "c");
        int n = Util.contar(new Caja<>());
        n = Util.contar(new Caja<String>());
        Caja<String> d = c.mapear(y -> y, "e");
        s = c.ocultar("f");
        s = propio("g");
        s = Util.identidad(Util.identidad("h"));
        Util.identidad(s);
        s = Util.recursivo("i");
        String[] ts = Util.repetir("j");
    }
}

class Init{
    static void main()
    { }
}
