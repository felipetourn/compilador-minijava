// Todos los caminos: if/else que retornan en ambas ramas (anidados y con bloques), bloque que retorna, while y for que no terminan (true, sin condicion, constantes con operadores, parentesis y ternario), return despues de un while no constante, void y constructores sin return, if con condicion constante y division por cero que no es constante
class A1 {
    int x;

    A1()
    {
        x = 1;
    }

    A1(int y)
    {
        if (y > 0) return;
        x = y;
    }

    int m1(boolean b)
    {
        if (b) return 1;
        else return 2;
    }

    int m2(boolean b)
    {
        if (b) { return 1; } else { if (!b) return 2; else { return 3; } }
    }

    boolean m3(int y)
    {
        {
            return y > 0;
        }
    }

    int m4()
    {
        while (true) { }
    }

    int m5()
    {
        for (;;) { }
    }

    int m6()
    {
        while ((1 < 2) && !false) { x++; }
    }

    int m7()
    {
        for (; true ? 3 > 2 : false;) { }
    }

    int m8(boolean b)
    {
        while (b) { return 1; }
        return 0;
    }

    void m9(boolean b)
    {
        if (b) return;
        while (b) ;
    }

    int m10()
    {
        if (false) { x = 2; }
        return x;
    }

    int m11()
    {
        while (1 / 0 == 0) { }
        return 0;
    }

    int m12(boolean b)
    {
        for (var i = 0; i < 3; i++) { if (b) return i; }
        return -1;
    }
}

class Init{
    static void main()
    { }
}
