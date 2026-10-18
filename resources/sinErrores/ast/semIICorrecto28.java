// Foreach: tipo declarado igual o mas general que el elemento, var, clase que implementa MiniIterable, heredada, interfaz que la extiende, generica con sustitucion y sobre this, MiniIterable directa y sin argumento, iterable que es una llamada, cuerpo sin bloque, misma variable en foreach sucesivos y anidados
class A1 {
    int m2()
    {
        return 1;
    }

    void m1(Lista l, SubLista sl, Recorrible r, Coleccion<B1> c, MiniIterable<String> m, MiniIterable raw)
    {
        int n = 0;
        for (String s : l) { }
        for (Object o : l) { }
        for (var s : l)
        {
            String t = s.toString();
        }
        for (var s : sl) s = null;
        for (var a : r) n = a.m2();
        for (A1 a : c) n = n + a.m2();
        for (B1 b : c.copia()) { }
        for (String s : m) { }
        for (Object o : raw) { }
        for (var s : l)
            for (var a : r) n = a.m2();
    }
}

class B1 extends A1 { }

class Lista implements MiniIterable<String> {
    void start() { }

    String next()
    {
        return null;
    }

    boolean hasNext()
    {
        return false;
    }
}

class SubLista extends Lista { }

interface Recorrible extends MiniIterable<A1> {
    int largo();
}

class Coleccion<E> implements MiniIterable<E> {
    void start() { }

    E next()
    {
        return null;
    }

    boolean hasNext()
    {
        return false;
    }

    Coleccion<E> copia()
    {
        for (E e : this) { }
        for (var e : this) { }
        return this;
    }
}

class Init{
    static void main()
    { }
}
