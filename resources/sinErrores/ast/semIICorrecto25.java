// Creacion de arreglos: primitivos, clases, interfaces, genericos instanciados, parametro de tipo en unidad de instancia, multidimensionales, tamanios calculados y encadenado
class A1 {
    void m1(int n)
    {
        int[] v = new int[10];
        var w = new int[n + 1];
        int[][] m = new int[3][n];
        A1[] objetos = new A1[n];
        I1[] figuras = new I1[5];
        Caja<String>[] cajas = new Caja<String>[10];
        var cantidad = new int[3].length;
        v = new int[v[0]];
        m[0] = new int[2];
    }
}

interface I1 { }

class Caja<T> {
    void m2()
    {
        var elementos = new T[10];
        T[] otros = elementos;
        Caja<T>[][] matriz = new Caja<T>[3][4];
    }
}

class Init{
    static void main()
    { }
}
