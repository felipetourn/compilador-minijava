// Conformidad en asignaciones: herencia de clases e interfaces, Object, null, arreglos y genericidad
class A1 {
    void herencia(A1 a, B2 b)
    {
        a = b;
        a = a;
    }

    void interfaces(I1 i1, I2 i2, C3 c, Object o)
    {
        i1 = i2;
        i1 = c;
        o = i1;
        o = c;
    }

    void objectYArreglos(int[] v, int[] w, String s, Object o)
    {
        v = w;
        o = v;
        o = s;
    }

    void nulos(A1 a, I1 i, int[] v, Caja<String> c)
    {
        a = null;
        i = null;
        v = null;
        c = null;
    }

    void genericidad(Caja<String> c, CajaHija<String> h, Caja<String>[] cs, Caja<String>[] ds)
    {
        c = h;
        cs = ds;
    }

    void primitivos(int x, char y, boolean z)
    {
        x = 1;
        y = 'a';
        z = true;
    }
}

class B2 extends A1 {
}

interface I1 {
}

interface I2 extends I1 {
}

class C3 implements I2 {
}

class Caja<T> {
    T contenido;

    void parametro(T otro)
    {
        contenido = otro;
        contenido = null;
    }
}

class CajaHija<T> extends Caja<T> {
}

class Init{
    static void main()
    { }
}
