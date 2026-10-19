///[SinErrores]
class Prueba {
    int x;

    Prueba() {
        this.x = 0;
    }

    Prueba m() {
        return this;
    }

    static void n() {
        var p = new Prueba();
        var q = p.m().m();
        var r = null;
    }
}
