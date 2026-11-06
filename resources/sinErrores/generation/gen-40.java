///<5.0>&<97.0>&<-3.0>&<7.0>&<2.0>&<12.0>&<4.0>&<1.5>&<8.0>&<6.0>&<0.0>&<1.0E9>&<1.234568E8>&<2.147484E9>&<-2.147484E9>&<9.0>&<10.0>&<66.0>&<20.0>&<21.0>&<30.0>&exitosamente
// Logro Floats y Coercion (coercion de int y char a float): inicializacion de local, asignacion, argumento de metodo estatico, return, inicializacion de atributo, ternario con destino float y ternario mixto int/float sin destino, expresion parentizada, cero, enteros grandes que se redondean (999999999 y 123456789), el maximo y el minimo int, argumento de constructor, de metodo dinamico y de metodo de interfaz, double (printD de un int) y cuerpo de una lambda que devuelve float
interface Medida {
    float valor(float x);
}

class Base {
    float total;

    Base(float inicial)
    {
        total = inicial;
    }
}

class Init implements Medida {
    float atributo = 6;

    Init()
    {
    }

    public float valor(float x)
    {
        return x;
    }

    static void mostrar(float f)
    {
        System.printS("<");
        System.printF(f);
        System.printSln(">");
    }

    static float tres()
    {
        return -3;
    }

    static void main()
    {
        float f = 5;
        Init.mostrar(f);
        f = 'a';
        Init.mostrar(f);
        Init.mostrar(Init.tres());
        Init.mostrar(7);
        boolean b = true;
        float g = b ? 2 : 3;
        Init.mostrar(g);
        Init.mostrar(12);
        Init.mostrar((4));
        Init.mostrar(b ? 1.5f : 2);
        Init.mostrar(b ? 8 : 0.5f);
        Init.mostrar(new Init().atributo);
        Init.mostrar(0);
        int nueve = 999999999;
        Init.mostrar(nueve);
        Init.mostrar(123456789);
        Init.mostrar(nueve * 2 + 147483649);
        Init.mostrar(-nueve * 2 - 147483650);
        Base base = new Base(9);
        Init.mostrar(base.total);
        Medida m = new Init();
        Init.mostrar(m.valor(10));
        Init.mostrar(new Init().valor('B'));
        System.printS("<");
        System.printD(20);
        System.printSln(">");
        Medida lambda = x -> 21;
        Init.mostrar(lambda.valor(0));
        Init.mostrar(b ? 30 : 'c');
    }
}
