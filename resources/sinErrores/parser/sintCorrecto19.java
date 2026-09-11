///[SinErrores]
class Expresiones {
    void probar() {
        int a = 1;
        int b = 2;
        int c;
        c = a + b * 2 - (a / b) % 2;
        c = -a + +b;
        c = !true == false ? 1 : 0;
        boolean r = a < b && b <= 10 || a != b;
        a++;
        b--;
        c = a > b ? a++ : b--;
        a = b = c;
    }
}
