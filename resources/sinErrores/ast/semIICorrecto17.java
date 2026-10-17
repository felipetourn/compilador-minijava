// Return: con valor conforme (generico, this, null, String como Object, asignacion), return; en void y constructor, sin retorno total y con codigo inalcanzable
class Caja<T> {
    T contenido;

    T obtener()
    {
        return contenido;
    }

    Caja<T> mismo()
    {
        return this;
    }

    Caja()
    {
        return;
    }
}

class A1 {
    void m1()
    {
        return;
    }

    int m2(boolean b)
    {
        if (b) return 1;
    }

    int m3()
    {
    }

    Object m4()
    {
        return "hola";
    }

    A1 m5()
    {
        return null;
    }

    int m6(int x)
    {
        return x = 3;
    }

    int m7()
    {
        return 1;
        var numero = 2;
    }
}

class Init{
    static void main()
    { }
}
