///[SinErrores]
// Lambdas en todas las posiciones y con las tres formas de cabecera: la lambda aparece como
// sentencia, en una declaracion, en un argumento, en un ternario, en un arreglo y anidada

class Alfa {
    void usar(int n) { }
    Alfa obtener() { }
    Alfa[] vector;
}

class Fabrica {
    static Alfa crear(int n) { }
}

class Lambdas {
    Alfa campo = x -> x;
    void cuerpo() {
        var a = x -> x;
        var b = x -> x + 1;
        var c = () -> x;
        var d = (x) -> x;
        var e = (x, y) -> x + y;
        Alfa.usar(x -> x);
        Alfa.usar((x) -> x.obtener());
        Alfa.usar((x, y) -> x.obtener().vector[0].obtener());
        var h = true ? x -> x : y -> y;
        var i = new Alfa[]{ x -> x, y -> y, };
        var j = x -> y -> x + y;
        var k = x -> (x) -> x;
        var l = x -> Fabrica.crear(x).obtener();
        var m = x -> new Alfa();
        var n2 = x -> x[0];
        var o = x -> x.obtener().vector[0];
        var p = x -> -x;
        var q = x -> !x;
        var r = x -> x + y * 2 - 1;
        if (flag) Alfa.usar(x -> x);
        while (flag) Alfa.usar(x -> x);
        for (var i = 0; i < 1; i = i + 1) Alfa.usar(x -> x);
        Alfa.usar(x -> x -> y -> 1);
    }
}
