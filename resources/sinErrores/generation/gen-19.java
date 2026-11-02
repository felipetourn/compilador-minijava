///9821&9822&9823&true&9824&9825&9826&9827&9828&OK&exitosamente
// Arreglos multidimensionales: tres dimensiones, arreglos de objetos con componentes en null, tamanios evaluados de izquierda a derecha, primera dimension en cero, creacion anidada en un tamanio y arreglos de char
class Nodo {
    int v;

    Nodo(int x)
    {
        v = x;
    }
}

class Contador {
    int n;

    Contador()
    {
        n = 0;
    }

    int sig(int k)
    {
        n = (n * 10) + k;
        return k;
    }
}

class Init{
    static void main()
    {
        var t = new int[2][3][4];
        t[1][2][3] = 9821;
        debugPrint(t[1][2][3]);
        debugPrint(t.length + t[0].length + t[1][2].length + 9813);
        debugPrint(t[1][1][1] + 9823);
        var ps = new Nodo[2][2];
        System.printBln(ps[1][0] == null);
        ps[0][1] = new Nodo(9824);
        debugPrint(ps[0][1].v);
        var c = new Contador();
        var w = new int[c.sig(2)][c.sig(3)];
        debugPrint(c.n + 9802);
        debugPrint(w[1].length + 9823);
        var vacio = new int[0][5];
        debugPrint(vacio.length + 9827);
        var r = new int[new int[2][3].length][2];
        debugPrint(r.length + 9826);
        var cs = new char[1][2];
        cs[0][0] = 'O';
        cs[0][1] = 'K';
        System.printC(cs[0][0]);
        System.printCln(cs[0][1]);
    }
}
