///9851&9852&9853&true&9854&9855&9856&9857&9858&OK&false&9860&exitosamente
// Logro Variables Locales Clasicas E5: varios declaradores con y sin inicializacion, inicializacion por defecto en 0 y null, declarador que usa uno anterior, locales de tipo clase y arreglo, mezcla con var, reinicializacion en cada vuelta de un while, bloques hermanos que reusan offsets y return dentro de bloques anidados con locales vivas
class Nodo {
    int v;

    Nodo(int x)
    {
        v = x;
    }
}

class Init{
    static int busca(int k)
    {
        int r = 0;
        {
            int a = 1, b = 2;
            if (k == 1)
            {
                int c = 9857;
                return c;
            }
            r = a + b;
        }
        {
            int d, e = 9853;
            r = r + e;
        }
        return r;
    }

    static void main()
    {
        int a = 9851, b, c = a + 1;
        debugPrint(a);
        debugPrint(c);
        debugPrint(b + 9853);
        Nodo n, p = new Nodo(9854);
        System.printBln(n == null);
        debugPrint(p.v);
        var w = 9855;
        int[][] m = new int[2][2];
        m[1][1] = w;
        debugPrint(m[1][1]);
        debugPrint(Init.busca(2));
        debugPrint(Init.busca(1));
        int i = 0, s = 0;
        while (i < 3)
        {
            int x;
            x = x + i;
            s = s + x;
            i = i + 1;
        }
        debugPrint(s + 9855);
        {
            char k = 'O', l = 'K';
            System.printC(k);
            System.printCln(l);
        }
        {
            boolean z;
            System.printBln(z);
        }
        debugPrint(a + 9);
    }
}
