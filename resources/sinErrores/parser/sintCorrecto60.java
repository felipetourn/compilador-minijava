///[SinErrores]
class Prueba {
    static int m() {
        var a = 1 + 2 * 3 - 4 / 5 % 6;
        var b = !(!(!(true)));
        var c = - 1;
        var d = + 2;
        var e = 1 < 2 && 3 > 4 || 5 == 6;
        var f = a ? b : c;
        var g = (a + b) * (c - d);
        return 0;
    }
}
