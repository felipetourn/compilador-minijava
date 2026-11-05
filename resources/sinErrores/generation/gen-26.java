///9881&9882&9883&9884&9885&9886&9887&9888&9889&exitosamente
// Logro Super Ejecutado E5: super.m() con enlace estatico (al metodo del padre aunque el hijo lo redefina, y al del abuelo si el padre lo hereda sin redefinir), super.x como lectura, destino y encadenado, y super sobre un metodo estatico sin dejar la pila corrida (las locales declaradas despues siguen bien)
class Nodo {
    int v;

    Nodo(int a)
    {
        v = a;
    }
}

class Abuelo {
    int base()
    {
        return 9881;
    }
}

class Padre extends Abuelo {
    int x;
    Nodo n;

    Padre()
    {
        x = 0;
        n = new Nodo(9884);
    }

    int quien()
    {
        return 9882;
    }

    static int doble(int k)
    {
        return k * 2;
    }
}

class Hijo extends Padre {
    Hijo()
    {
        super();
    }

    int quien()
    {
        return 1;
    }

    int base()
    {
        return 2;
    }

    void probar()
    {
        debugPrint(super.base());
        debugPrint(super.quien());
        super.x = 9883;
        debugPrint(x);
        debugPrint(super.n.v);
        super.n.v = 9885;
        debugPrint(n.v);
        var antes = 7;
        var s = super.doble(4943);
        var despues = antes + 9880;
        debugPrint(s);
        debugPrint(despues);
    }
}

class Init{
    static void main()
    {
        var h = new Hijo();
        h.probar();
        debugPrint(h.quien() + 9887);
        debugPrint(h.x + 6);
    }
}
