// Cuerpos de lambda: void con asignacion, ++, llamada que devuelve valor y creacion; asignacion como cuerpo no void; ternario en el cuerpo; parametros con el mismo nombre en lambdas hermanas y local con ese nombre despues; metodo estatico en el cuerpo; acceso a un atributo a traves del parametro; lambda dentro de un for
interface Op1 {
    int apply(int x);
}

interface Accion {
    void ejecutar();
}

interface Setter {
    void set(int[] a);
}

interface Poner {
    int poner(int[] a);
}

interface Comparador {
    boolean menor(int a, int b);
}

interface ToInt {
    int f(A1 o);
}

interface Imprimir {
    void imprimir(int n);
}

class A1 {
    int a;

    static int doble(int n)
    {
        return n * 2;
    }

    void m1()
    {
        Setter s = (arr) -> arr[0] = 1;
        Setter i = arr -> arr[0]++;
        Accion v = () -> A1.doble(3);
        Accion c = () -> new A1();
        Poner p = arr -> arr[0] = 5;
        Op1 abs = x -> x < 0 ? -x : x;
        Op1 f = x -> x;
        Op1 g = x -> x + 1;
        int x = 3;
        Op1 d = n -> doble(n);
        ToInt t = o -> o.a;
        Comparador cmp = (a, b) -> a < b;
        Imprimir imp = n -> System.printIln(n);
        for (int k = 0; k < 3; k++)
        {
            Op1 inc = y -> y + 1;
        }
    }
}

class Init{
    static void main()
    { }
}
