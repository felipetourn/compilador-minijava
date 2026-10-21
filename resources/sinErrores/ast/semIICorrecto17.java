// Return: con valor conforme (generico, this, null, String como Object, asignacion) y return; en void y constructor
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
}

class Init{
    static void main()
    { }
}
