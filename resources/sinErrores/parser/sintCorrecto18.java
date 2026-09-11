///[SinErrores]
class Control {
    void ejecutar() {
        var x = 5;
        int a, b = 2, c;
        if (x > 0) {
            a = 1;
        } else if (x < 0) {
            a = -1;
        } else {
            a = 0;
        }

        while (a < 10) {
            a = a + 1;
        }

        for (int i = 0; i < 10; i++) {
            b = b + i;
        }

        for (var j = 0; ; j++) {
            if (j > 5) {
                a = j;
            }
        }

        return;
    }

    int calcular() {
        return 42;
    }
}
