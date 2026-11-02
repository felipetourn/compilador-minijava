///9101&9202&OK&9303&9404&true&9505&9606&9707&exitosamente
// Arreglos de una dimension: creacion, length, carga y guardado de componentes, componentes en cero, arreglos de char y de objetos, alias, postfijo sobre una componente, arreglo como atributo y como parametro
class Nodo {
    int v;

    Nodo(int x)
    {
        v = x;
    }
}

class Bolsa {
    int[] datos;

    Bolsa(int n)
    {
        datos = new int[n];
    }

    static int suma(int[] w)
    {
        var s = 0;
        var k = 0;
        while (k < w.length)
        {
            s = s + w[k];
            k = k + 1;
        }
        return s;
    }
}

class Init{
    static void main()
    {
        var a = new int[5];
        var i = 0;
        while (i < a.length)
        {
            a[i] = i * 10;
            i = i + 1;
        }
        debugPrint(a[3] + 9071);
        debugPrint(a.length + 9197);
        var c = new char[2];
        c[0] = 'O';
        c[1] = 'K';
        System.printC(c[0]);
        System.printCln(c[1]);
        var z = new int[3];
        debugPrint(z[2] + 9303);
        var ps = new Nodo[2];
        ps[1] = new Nodo(9404);
        debugPrint(ps[1].v);
        System.printBln(ps[0] == null);
        int[] b = a;
        b[4] = 9505;
        debugPrint(a[4]);
        a[1]++;
        debugPrint(a[1] + 9595);
        var bolsa = new Bolsa(3);
        bolsa.datos[0] = 9700;
        bolsa.datos[2] = 7;
        debugPrint(Bolsa.suma(bolsa.datos));
    }
}
