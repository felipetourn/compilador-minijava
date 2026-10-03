///[SinErrores]
// Los tres identificadores y las tres familias de literales en un mismo cuerpo, con los
// predefinidos usados como tipos y como llamadas estaticas

class Texto {
}

class Numeros {
    void cuerpo(char c) {
        System.printI(1);
        System.printB(true);
        System.printC('a');
        System.printS("hola");
        System.println();
        System.read();
        System.debugPrint(1);
        var s = "texto";
        var c1 = 'a';
        var c2 = '\n';
        var c3 = '\u0041';
        var c4 = '\'';
        var n1 = 0;
        var n2 = 123456789;
        var f1 = 1.5;
        var f2 = 1.5f;
        var f3 = 1e10;
        var f4 = 1.5e-3f;
        var d1 = 1.0;
        var d2 = 1e10d;
        var b1 = true;
        var b2 = false;
        var nulo = null;
        Texto t = null;
        String cadena = "";
        Object o = null;
    }
}
