///[SinErrores]
// Sentencias de control, bloques y returns

class Control {

    static void condicionales() {
        if (flag) ;
        if (flag) contador++;
        if (flag) { }
        if (flag) { contador++; }
        if (flag) contador++; else contador--;
        if (flag) { contador++; } else { contador--; }
        if (flag) ; else ;
        if (flag) contador++;
        else if (otro) contador--;
        else contador = 0;
        if (a == 1) { } else if (a == 2) { } else if (a == 3) { } else { }
        if (metodo()) ;
        if (this.campo > 0 && flag) ;
        if (flag ? a : b) ;
    }

    static void danglingElse() {
        if (a)
            if (b)
                contador++;
            else
                contador--;

        if (a) {
            if (b) contador++;
        } else {
            contador--;
        }
    }

    static void bucles() {
        while (flag) ;
        while (flag) contador++;
        while (flag) { }
        while (flag) { contador++; }
        while (metodo()) ;
        while (a < b && flag) { contador++; }
        while (flag) while (otro) ;
        while (flag) if (otro) contador++; else contador--;
        while (flag) for (;;) ;
    }

    static void bloques() {
        { }
        { ; }
        { { } }
        { { { ; } } }
        {
            int a;
            {
                int b = 1;
                {
                    contador++;
                }
            }
        }
        ;
        ;;
    }

    int conValor() {
        return 1;
    }

    int conExpresion() {
        return a + b * 2;
    }

    int conTernario() {
        return flag ? 1 : 2;
    }

    Persona conReferencia() {
        return this.campo.metodo();
    }

    int[] conArreglo() {
        return new int[]{ 1, 2 };
    }

    void sinValor() {
        return;
    }

    void enRama() {
        if (flag) return; else return;
    }
}

class Persona {
}
