// Llamadas encadenadas: instancia y static mediante receptor, heredadas, de interfaz, genericas con sustitucion en argumentos y retorno, cadenas de llamadas y atributos, toString de arreglos, String y Object
class A1 {
    int x;

    int m1(int a)
    {
        return a;
    }

    static int m2()
    {
        return 2;
    }

    A1 yo()
    {
        return this;
    }

    void m3(A1 a, C1 c, I1 i, Caja<String> caja, int[] v)
    {
        int n = a.m1(3);
        n = a.m2();
        n = c.m1(n);
        n = i.m4(n);
        boolean ok = caja.poner("hola");
        String s = caja.sacar();
        n = a.yo().yo().x;
        a.yo().x = n;
        s = v.toString();
        s = "texto".toString();
        s = a.toString();
        n = this.m1(1);
    }
}

class C1 extends A1 { }

interface I1 {
    int m4(int y);
}

class Caja<T> {
    boolean poner(T x)
    {
        return true;
    }

    T sacar()
    {
        return null;
    }
}

class Init{
    static void main()
    { }
}
