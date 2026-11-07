///<a:3>&<b:7>&<c:4>&<d:10>&<e:2>&<f:par>&<g:impar>&<h:5>&exitosamente
// Optimizacion peephole: asignaciones como sentencia a locales y atributos (sin DUP y POP), bloques sin variables locales, condiciones negadas en if y while (NOT seguido de salto), codigo despues de return en ambas ramas de un if, saltos a la etiqueta siguiente y etiquetas pegadas a la instruccion siguiente
class Contador {
    int valor;

    void sumar(int n)
    {
        valor = valor + n;
    }
}

class Init {
    static void mostrar(String etiqueta, int i)
    {
        System.printS("<" + etiqueta + ":");
        System.printI(i);
        System.printSln(">");
    }

    static int signo(int x)
    {
        if (x < 0) {
            return 0 - 1;
        } else {
            return 1;
        }
    }

    static String paridad(int x)
    {
        if (!(x % 2 == 0)) {
            return "impar";
        }
        return "par";
    }

    static void main()
    {
        int a = 1;
        a = a + 2;
        Init.mostrar("a", a);
        Contador c = new Contador();
        c.sumar(3);
        c.sumar(4);
        Init.mostrar("b", c.valor);
        {
            {
                a = a + 1;
            }
        }
        Init.mostrar("c", a);
        int i = 0;
        while (!(i >= 10)) {
            i = i + 1;
        }
        Init.mostrar("d", i);
        Init.mostrar("e", Init.signo(5) - Init.signo(-3));
        System.printSln("<f:" + Init.paridad(4) + ">");
        System.printSln("<g:" + Init.paridad(7) + ">");
        boolean b = false;
        int h = 0;
        if (!b) {
            h = 5;
        }
        Init.mostrar("h", h);
    }
}
