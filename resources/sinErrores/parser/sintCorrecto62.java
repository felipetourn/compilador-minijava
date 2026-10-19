///[SinErrores]
// Estructuras de control anidadas: if-else if-else, while, for clasico,
// bloques, sentencias vacias, var local y inicializaciones complejas.

class Control {
    static int clasificar(int x) {
        if (x < 0) {
            return -1;
        } else if (x == 0) {
            return 0;
        } else {
            return 1;
        }
    }

    static int contarPositivos(int[] datos) {
        int n = 0;
        for (var i = 0; i < datos.length; i = i + 1) {
            int v = datos[i];
            if (v > 0) {
                n = n + 1;
                ;
            } else {
                ;
            }
        }
        return n;
    }

    static int factorial(int n) {
        int r = 1;
        while (n > 1) {
            r = r * n;
            n = n - 1;
        }
        return r;
    }

    static void ejemploMixto(int[] datos) {
        var i = 0;
        while (i < datos.length) {
            var v = datos[i];
            if (v > 0) {
                var j = 0;
                while (j < v) {
                    j = j + 1;
                }
            } else if (v < 0) {
                for (var k = 0; k < 3; k = k + 1) {
                    ;
                }
            } else {
                ;
            }
            i = i + 1;
        }
    }
}
