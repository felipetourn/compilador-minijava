// Floats y coercion: literales float y double, ampliacion char-int-float-double en asignaciones, argumentos, retornos, lambdas e inicializadores de arreglos, constantes int a char, promocion en operadores, comparaciones e igualdad numericas, ++ y -- sobre char y float, concatenacion con int y char, ternarios numericos, indices char y condiciones float constantes
interface Fop {
    float aplicar(float x);
}

class A1 {
    float campo = 1;
    double precision = 'z';

    A1(float a, double b)
    {
    }

    A1()
    {
    }

    float m2(float x, int y)
    {
        return y;
    }

    double m3()
    {
        return 2.5f;
    }

    int m4()
    {
        while (1.5f > 1) { }
    }

    int m5()
    {
        for (; 1.0 / 0 > 1e300;) { }
    }

    void m1(boolean b, int i, char c, float f)
    {
        float f1 = 1;
        float f2 = 'a';
        float f3 = 2.5f;
        double d1 = f;
        double d2 = 1.5;
        double d3 = 1e10;
        float cero = 0.0f;
        float maximo = 3.4028235e38f;
        int i1 = 'a';
        char c1 = 65;
        char c2 = 'a' + 1;
        char c3 = b ? 'a' : 66;
    }

    void m6(boolean b, int i, char c, float f, double d)
    {
        float x = i + f;
        double y = d * 2;
        int k = 'a' + 'b';
        float q = 7 % 2.5f;
        int u = -'a';
        float v = -f;
        boolean r = 'a' < 98;
        r = 1.5f >= 1;
        r = 'a' == 97;
        r = 1 == 1.0f;
        r = f != d;
        c++;
        f--;
        String s = "a" + 1 + 'b';
        s = 1 + 2 + "c";
        s = 'x' + "y";
        s = "n" + null;
        float t = b ? 1 : 2.5f;
        int t2 = b ? 'a' : 1;
        double t3 = b ? f : d;
        float z = m2(1, 'a');
        A1 a = new A1(i, f);
        Fop g = w -> w + 1;
        Fop h = w -> 2;
        float[] fs = new float[]{ 1, 'a', 2.5f };
        int[] is = new int['b'];
        is['a'] = 3;
        fs[c] = is[0];
    }
}

class Init{
    static void main()
    { }
}
