///2101&2202&2303&2404&exitosamente
// Objetos: constructor con parametros, atributos, llamadas de instancia con this implicito y encadenadas, metodo privado, this y metodo estatico por receptor
class Punto {
    int x;
    int y;

    Punto(int a, int b)
    {
        x = a;
        y = b;
    }

    int suma()
    {
        return x + y;
    }

    private int doble(int v)
    {
        return v * 2;
    }

    int sumaDoble()
    {
        return doble(suma());
    }

    Punto mover(int d)
    {
        x = x + d;
        return this;
    }

    static int cero()
    {
        return 0;
    }
}

class Init{
    static void main()
    {
        var p = new Punto(2000, 101);
        debugPrint(p.suma());
        var q = new Punto(1000, 101);
        debugPrint(q.sumaDoble());
        debugPrint(p.mover(202).suma() + p.cero());
        debugPrint(p.mover(101).x + p.y);
    }
}
