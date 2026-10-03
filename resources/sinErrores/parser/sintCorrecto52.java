///[SinErrores]
// Todas las formas de crear objetos y arreglos: con y sin argumentos, con diamante, con tipos
// parametrizados, y los inicializadores de arreglo con y sin dimension

class Alfa<T> {
    Alfa() { }
    Alfa(T t) { }
    T obtener() { }
    void usar() { }
}

class Fabrica {
    static Alfa<String> crear() { }
    static Alfa<String> crear(int n) { }
}

class Creaciones {
    void cuerpo(int n) {
        var a = new Alfa();
        var b = new Alfa(1);
        var c = new Alfa<String>();
        var d = new Alfa<String>(1);
        var e = new Alfa<>();
        var f = new Alfa<String>(n);
        var g = Fabrica.crear();
        var h = Fabrica.crear().obtener();
        var i = Fabrica.crear(1).usar();
        var j = new Alfa<Alfa<String>>().obtener();
        var k = new int[1];
        var l = new int[n];
        var m = new int[n][n];
        var n2 = new int[]{};
        var o = new int[]{ 1, 2, 3 };
        var p = new int[][]{};
        var q = new int[][]{ { 1 }, {}, { 2, 3, } };
        var r = new int[][][]{ { { 1 } } };
        var s = new Alfa[]{ null };
        var t = new Alfa[]{ new Alfa<String>() };
        var u = new int[]{ 1 }[0];
        var v = new int[n][0][n - 1];
    }
}
