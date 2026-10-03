///[SinErrores]
// Todas las alternativas de <Sentencia> con sus variantes: vacia, declaracion local, return,
// if, while, bloque, for, llamada y expresion

class Sentencias {
    void cuerpo(int n) {
        ;
        var a = 1;
        int b = 2, c;
        boolean d;
        Alfa e;
        Alfa<String> f;
        Alfa[] g;
        int[][] h;
        Alfa<String>[] i;
        return;
        if (n > 0) return;
        if (n > 0) { return; } else return;
        if (n > 0) if (n > 1) return; else return;
        while (n > 0) n = n - 1;
        while (n > 0) { n = n - 1; }
        { ; { ; } }
        for (;;) ;
        for (int j = 0; j < n; j = j + 1) ;
        for (int j = 0; j < n; j = j + 1) { ; }
        for (var j = 0; j < n; j = j + 1) ;
        for (var x : lista) ;
        for (int x : lista) ;
        for (Alfa x : lista) ;
        for (Alfa<String> x : lista) ;
        for (int[] x : matriz) ;
        Fabrica.crear();
        Alfa.metodo();
        e.m();
        this.m();
        f.m();
        g[0].m();
        g[0][1] = 2;
        h[0][1] = 2;
        n = n + 1;
        n = n == 1 ? 2 : 3;
        c = n--;
        c = -n;
        c = !d;
        c = n % 2;
        lista = null;
    }
}
