///9871&9872&9873&9874&9875&9876&9877&true&9878&9879&exitosamente
// Logro Atributos Inicializados E5: cada atributo se inicializa una sola vez; sin super(...) el constructor inicializa toda la cadena antes del cuerpo (tambien el constructor por defecto y uno de cuerpo vacio), con super(...) el padre inicializa lo suyo y despues el hijo los propios; atributos privados del padre, inicializador que usa un atributo anterior, inicializador que llama a un metodo redefinido, padre generico y super con argumentos
class Raiz {
    int traza = 0;
    int a = paso(1);

    int paso(int k)
    {
        traza = (traza * 10) + k;
        return k;
    }
}

class Medio extends Raiz {
    private int b = paso(2);

    Medio()
    {
        traza = (traza * 10) + 7;
    }

    int verB()
    {
        return b;
    }
}

class ConSuper extends Medio {
    int c = paso(3);

    ConSuper()
    {
        super();
    }
}

class SinSuper extends Medio {
    int d = paso(4);

    SinSuper()
    { }
}

class PorDefecto extends Raiz {
    int e = paso(5);
    int e2 = e + 1;
}

class Redefine extends Raiz {
    int f = paso(6);

    int paso(int k)
    {
        traza = (traza * 10) + k + 1;
        return k;
    }
}

class Caja<T> {
    int traza = 0;
    T valor = null;
    int g = sumar(8);

    int sumar(int k)
    {
        traza = (traza * 10) + k;
        return k;
    }
}

class CajaTexto extends Caja<String> {
    int h = sumar(9);

    CajaTexto(int x)
    {
        traza = (traza * 10) + x;
    }
}

class Nieta extends CajaTexto {
    int j = sumar(5);

    Nieta()
    {
        super(4);
    }
}

class Init{
    static void main()
    {
        var cs = new ConSuper();
        debugPrint(cs.traza == 1273 ? 9871 : 1);
        var ss = new SinSuper();
        debugPrint(ss.traza == 124 ? 9872 : 1);
        debugPrint(ss.verB() == 2 ? 9873 : 1);
        var pd = new PorDefecto();
        debugPrint(pd.traza == 15 ? 9874 : 1);
        debugPrint(pd.e2 == 6 ? 9875 : 1);
        var rd = new Redefine();
        debugPrint(rd.traza == 27 ? 9876 : 1);
        var ct = new CajaTexto(3);
        debugPrint(ct.traza == 893 ? 9877 : 1);
        System.printBln(ct.valor == null);
        var nt = new Nieta();
        debugPrint(nt.traza == 8945 ? 9878 : 1);
        var md = new Medio();
        debugPrint(md.traza == 127 ? 9879 : 1);
    }
}
