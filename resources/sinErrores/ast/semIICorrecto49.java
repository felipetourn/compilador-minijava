// Expresiones complejas: operadores binarios, unarios, incremento,
// decremento, asignacion, ternario anidado, arrays multidimensionales
// y llamadas estaticas encadenadas.

class Calculadora {
    static int abs(int x) {
        return x < 0 ? -x : x;
    }

    static int signo(int x) {
        if (x > 0) {
            return 1;
        } else if (x < 0) {
            return -1;
        } else {
            return 0;
        }
    }

    static void llenar(int[] v, int[][] m) {
        for (var i = 0; i < 5; i = i + 1) {
            v[i] = i * 2 - 4;
        }
        for (var i = 0; i < 3; i = i + 1) {
            for (var j = 0; j < 3; j = j + 1) {
                m[i][j] = i + j;
            }
        }
    }

    static int procesar(int[] v) {
        int resultado = 0;
        for (var i = 0; i < 5; i = i + 1) {
            var valor = v[i];
            var a = abs(valor);
            var b = signo(valor);
            var c = (a > 2 ? a : b) + i;
            i = i + 1;
            resultado = resultado + c;
        }
        return resultado;
    }

    static int sumaMatriz(int[][] m) {
        int s = 0;
        for (var i = 0; i < 3; i = i + 1) {
            for (var j = 0; j < 3; j = j + 1) {
                var celda = m[i][j];
                if (celda % 2 == 0) {
                    s = s + celda;
                }
            }
        }
        return s;
    }
}

class Main {
    static void run() {
        var v = new int[5];
        var m = new int[3][3];
        Calculadora.llenar(v, m);
        var r = Calculadora.procesar(v);
        var mm = Calculadora.sumaMatriz(m);
    }
}
