///<a:1>&<b:5>&<c:3>&<d:3>&<e:6>&exitosamente
// Sentencia vacia en todas sus posiciones: suelta, repetida, como cuerpo de if, de else, de while y de for, y dentro de bloques
class Contador {
    int n;

    Contador()
    {
        n = 0;
    }

    int avanzar()
    {
        n = n + 1;
        return n;
    }
}

class Init {
    static void mostrar(String etiqueta, int v)
    {
        System.printS("<");
        System.printS(etiqueta);
        System.printS(":");
        System.printI(v);
        System.printSln(">");
    }

    static void main()
    {
        ;
        var c = new Contador();
        ;;
        if (c.avanzar() == 1) ;
        Init.mostrar("a", c.n);
        while (c.avanzar() < 5) ;
        Init.mostrar("b", c.n);
        var d = new Contador();
        for (; d.avanzar() < 3;) ;
        Init.mostrar("c", d.n);
        if (d.n == 3) ; else d.n = 100;
        if (d.n != 3) d.n = 200; else ;
        Init.mostrar("d", d.n);
        var s = 0;
        for (var i = 0; i < 3; i++)
        {
            ;
            s = s + i;
            ;
        }
        { ; }
        Init.mostrar("e", s + 3);
    }
}
