// Variables locales clasicas: primitivas, multiples, de clase, de interfaz con lambda, genericas instanciadas, de variable de tipo, arreglos, subtipos, mismo nombre que un atributo, nombres reusados en bloques hermanos y despues de un for, y declaraciones dentro de for y foreach
interface Op1 {
    int apply(int x);
}

class Base {
}

class Hija extends Base {
}

class Caja<T> {
    T contenido;

    T sacar()
    {
        T t = contenido;
        T[] ts = null;
        return t;
    }
}

class Lista implements MiniIterable<String> {
    void start() { }
    String next() { return "a"; }
    boolean hasNext() { return false; }
}

class A1 {
    int attr;

    void m1(int p)
    {
        int a;
        boolean b = true;
        char c = 'x';
        int d = 1, e, f = d + p;
        a = d + f;
        e = a;
        String s = "hola";
        Base o = new Hija();
        Hija h = null;
        Op1 op = x -> x * 2;
        Caja<String> cs = new Caja<String>();
        Caja<Caja<String>> ccs = new Caja<Caja<String>>();
        int[] arr = new int[3];
        String[] ss = new String[a];
        int attr = 2;
        {
            int z = 1;
        }
        {
            boolean z = b;
        }
        for (int i = 0; i < 3; i = i + 1) {
            int j = i;
        }
        int i = 0;
        int j = op.apply(i);
        for (String elem : new Lista()) {
            String otro = elem;
        }
        String elem = cs.sacar();
    }
}

class Init{
    static void main()
    {
        int n = 1;
        A1 a = new A1();
        a.m1(n);
    }
}
