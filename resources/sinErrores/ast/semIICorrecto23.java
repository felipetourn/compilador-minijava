// Acceso a arreglos: simple y multidimensional, como destino, indices calculados, encadenado con atributos y metodos, this, genericos y length de una fila
class A1 {
    int x;
    int[] datos;

    int m1(int[] v, int[][] matriz, A1[] objetos, Caja<String>[] cajas, String[] textos)
    {
        int n = v[0];
        v[1] = n;
        v[n + 1] = v[n] * 2;
        int[] fila = matriz[0];
        matriz[1] = fila;
        matriz[0][1] = matriz[1][0];
        n = matriz[0].length;
        objetos[0].x = 3;
        n = objetos[n].x;
        A1 a = objetos[0];
        String s = cajas[0].contenido;
        s = textos[v[0]];
        s = textos[0].toString();
        datos[0] = 1;
        this.datos[1] = datos[0];
        return objetos[0].datos[0];
    }
}

class Caja<T> {
    T contenido;
    T[] elementos;

    T primero()
    {
        return elementos[0];
    }
}

class Init{
    static void main()
    { }
}
