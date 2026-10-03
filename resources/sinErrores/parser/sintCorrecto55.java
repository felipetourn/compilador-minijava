///[SinErrores]
// Operadores y expresiones: todas las familias de <OperadorBinario>, los unarios, los postfijos,
// el ternario, la asignacion y los accesos encadenados mas largos

class Alfa {
    Alfa[] vector;
    Alfa siguiente;
    int[] numeros;
    int valor;
    Alfa obtener() { }
    Alfa obtener(int n) { }
}

class Operadores {
    void cuerpo(int a, int b, boolean c, Alfa r) {
        var l1 = a || b;
        var l2 = a && b;
        var l3 = a == b;
        var l4 = a != b;
        var l5 = a < b;
        var l6 = a > b;
        var l7 = a <= b;
        var l8 = a >= b;
        var l9 = a + b;
        var l10 = a - b;
        var l11 = a * b;
        var l12 = a / b;
        var l13 = a % b;
        var l14 = a + b * 2 - 3 / 4 % 5;
        var l15 = +a;
        var l16 = -a;
        var l17 = !c;
        var l18 = a++;
        var l19 = a--;
        var l20 = c ? a : b;
        var l21 = (a + b) * c;
        var l22 = ((a));
        r.valor = a;
        r.obtener().obtener().obtener();
        r.obtener(1).siguiente.obtener(2).valor = a;
        r.vector[0].siguiente.obtener().valor = b;
        r.numeros[a] = r.numeros[b];
        r.numeros[a][b] = 1;
        a = b;
        r = null;
        r.vector = null;
        r.numeros = null;
    }
}
