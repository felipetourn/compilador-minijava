// Atributos inicializados: atributos anteriores y heredados, atributo posterior a traves de this, metodo de instancia, this, creaciones, lambdas, ternario, variable de tipo con null y metodos que usan todos los atributos
interface Op1 {
    int apply(int x);
}

class Base {
    int heredado = 5;
}

class A1 extends Base {
    int a = 1;
    int b = a + heredado;
    int c = this.d;
    int d = m(a);
    A1 yo = this;
    String s = "hola";
    int[] arr = new int[a];
    Op1 f = x -> x + 1;
    Op1 g = (y -> y);
    boolean t = a < b ? true : false;

    int m(int n)
    {
        return n;
    }

    void usar()
    {
        a = d;
        b = c;
    }
}

class Caja<T> {
    T contenido = null;
    Caja<T> otra = null;
}

class Init{
    static void main()
    { }
}
