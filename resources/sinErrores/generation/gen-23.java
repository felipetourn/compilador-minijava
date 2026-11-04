///9831&9832&9833&9834&9835&9836&9837&OK&true&9838&9839&9840&9841&9842&9843&exitosamente
// Logro Ternario E5: ramas int, solo se evalua la rama elegida, ternarios anidados en un return, ramas char e int, ramas char, referencias con null, ternario como tamanio, indice y condicion de while, y combinado con && y ||
class Contador {
    int n;

    Contador()
    {
        n = 0;
    }

    int marca(int k, int v)
    {
        n = (n * 10) + k;
        return v;
    }
}

class Nodo {
    int v;

    Nodo(int x)
    {
        v = x;
    }
}

class Init{
    static int clasificar(int x)
    {
        return x < 0 ? 1 : (x == 0 ? 2 : 3);
    }

    static void main()
    {
        var t = true;
        var f = false;
        debugPrint(t ? 9831 : 1);
        debugPrint(f ? 1 : 9832);
        var c = new Contador();
        var r = t ? c.marca(1, 9833) : c.marca(2, 0);
        debugPrint(r);
        var s = f ? c.marca(3, 0) : c.marca(4, 9834);
        debugPrint(s);
        debugPrint(c.n + 9821);
        var neg = 0 - 5;
        debugPrint((Init.clasificar(neg) * 100) + (Init.clasificar(0) * 10) + Init.clasificar(7) + 9713);
        var i9 = 9759;
        debugPrint((t ? 'O' : i9) + 9758);
        var letra = t ? 'O' : 'X';
        System.printC(letra);
        System.printCln(f ? 'X' : 'K');
        var p = new Nodo(9838);
        var q = f ? p : null;
        System.printBln(q == null);
        var p2 = t ? p : null;
        debugPrint(p2.v);
        var a = new int[t ? 3 : 1];
        debugPrint(a.length + 9836);
        a[f ? 0 : 2] = 9840;
        debugPrint(a[2]);
        var i = 0;
        var acc = 0;
        while ((i < 3) ? t : f)
        {
            acc = acc + i;
            i = i + 1;
        }
        debugPrint(acc + 9838);
        var j = 2;
        debugPrint(((i == 3) && (j > 0)) ? 9842 : 0);
        debugPrint(((j < 0) || (i == 3)) ? ((j == 2) ? 9843 : 1) : 2);
    }
}
