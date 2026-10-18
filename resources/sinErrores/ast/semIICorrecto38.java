// Inicializadores de arreglos: atributo, var, vacio, coma final, anidados (tambien vacios), expresiones y llamadas como elementos, null en arreglo de referencias, lambdas, encadenado con length y variable de tipo
interface Op1 {
    int apply(int x);
}

class A1 {
    int[] v = new int[]{ 1, 2 };

    int m()
    {
        return 3;
    }

    void m1(int a)
    {
        var w = new int[]{ a };
        int[] e = new int[]{ };
        int[] coma = new int[]{ 1, 2, };
        int[][] mat = new int[][]{ { }, { 1, 2 }, { a + 1, m() } };
        String[] textos = new String[]{ "a", null };
        Op1[] fs = new Op1[]{ x -> x, y -> y + 1 };
        int n = new int[]{ 1, 2 }.length;
    }
}

class Caja<T> {
    void m1()
    {
        T[] ts = new T[]{ null };
    }
}

class Init{
    static void main()
    { }
}
