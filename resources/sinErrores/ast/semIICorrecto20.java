// Creacion de objetos: constructor por defecto y declarados, subclase, Object, generica con sustitucion en los argumentos, dentro de la clase generica y como argumento
class A1 {
    A1(int x, String s)
    {
    }

    A1()
    {
    }
}

class B1 extends A1 { }

class Caja<T> {
    Caja(T x)
    {
    }

    Caja<T> copia(T x)
    {
        return new Caja<T>(x);
    }
}

class C1 {
    int m2(A1 a, Caja<String> c)
    {
        return 1;
    }

    void m1(A1 a)
    {
        var a1 = new A1();
        A1 a2 = new A1(1, "hola");
        a = new B1();
        Object o = new Object();
        Caja<String> c = new Caja<String>("texto");
        var d = new Caja<A1>(new B1());
        var r = m2(new A1(), new Caja<String>(null));
    }
}

class Init{
    static void main()
    { }
}
