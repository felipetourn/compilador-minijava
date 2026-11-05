///<Caja>&<CajaGrande>&<mio>&<Persona>&<String>&<Object>&<Gen>&exitosamente
// Logro toString REAL: toString de Object devuelve el nombre de la clase del receptor (dinamico: por variable de tipo Object, de la clase padre y de una interfaz), una redefinicion conserva la propia, un String da String (no tiene metodos propios, Semantica Completa), un arreglo da Object y una clase generica da su nombre sin argumentos
class Caja {
    int v;

    Caja(int x)
    {
        v = x;
    }
}

class CajaGrande extends Caja {
    CajaGrande()
    {
        super(1);
    }
}

class Propia {
    String toString()
    {
        return "mio";
    }
}

interface Nombrable {
    int id();
}

class Persona implements Nombrable {
    int id()
    {
        return 1;
    }
}

class Gen<T> {
}

class Init{
    static void mostrar(String s)
    {
        System.printS("<");
        System.printS(s);
        System.printSln(">");
    }

    static void main()
    {
        Object o = new Caja(2);
        Init.mostrar(o.toString());
        Caja c = new CajaGrande();
        Init.mostrar(c.toString());
        Init.mostrar(new Propia().toString());
        Nombrable n = new Persona();
        Init.mostrar(n.toString());
        Init.mostrar("hola".toString());
        var arr = new int[2];
        Init.mostrar(arr.toString());
        Init.mostrar(new Gen<String>().toString());
    }
}
