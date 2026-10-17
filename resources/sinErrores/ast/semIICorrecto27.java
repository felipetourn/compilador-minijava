// For clasico: declaracion tipada y var, asignacion como inicializacion, partes vacias, ++ y --, asignacion como actualizacion, cuerpo sin bloque, misma variable en fors sucesivos y fors anidados
class A1 {
    int x;

    int m1(int n)
    {
        int s = 0;
        for (int i = 0; i < n; i++) s = s + i;
        for (int i = n; i > 0; i--) { s = s - 1; }
        for (var j = 0; j < n; j = j + 2)
        {
            int k = j;
            s = s + k;
        }
        int t;
        for (t = 0; t < n; t++) { }
        for (x = 0; m2(x); x++) { }
        for (; s > 0; ) s--;
        for (int i = 0; ; i++)
        {
            if (i > n) return s;
        }
    }

    void m3()
    {
        for (;;)
        {
            for (int i = 0; i < 3; i++)
                for (int j = i; j < 3; j++) x = i + j;
        }
    }

    boolean m2(int k)
    {
        return k < 10;
    }
}

class Init{
    static void main()
    { }
}
