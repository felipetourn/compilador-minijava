///[SinErrores]
// Cuerpos de lambda sin this: recorre todas las producciones SinThis.
// Cada sentencia usa una lambda cuyo cuerpo pasa por una rama distinta.

class CuerposSinThis<T> {

    void primarios() {
        var a = x -> "texto";
        var b = x -> y;
        var c = x -> y();
        var d = x -> y(1, 2, 3);
        var e = x -> Fabrica.crear(1, 2);
        var f = x -> y.campo.metodo(1)[0].otro();
        var g = x -> y[0][1];
        var h = x -> y++;
        var i = x -> y--;
        var j = x -> 1;
        var k = x -> null;
    }

    void operadores() {
        var a = x -> -y;
        var b = x -> !y && z || w;
        var c = x -> y + -z * !w;
        var d = x -> y = z = 1;
        var e = x -> y ? 1 : z ? 2 : 3;
        var f = x -> y + "texto" + new Persona() + Fabrica.crear() + z.campo + w();
        var g = x -> y + (z) + (1) + (z -> z);
        var h = x -> -(y) + !(z);
    }

    void creaciones() {
        var a = x -> new Persona();
        var b = x -> new Persona(1, y);
        var c = x -> new Lista<>(y);
        var d = x -> new Lista<Persona>(y);
        var e = x -> new Caja<Lista<T>>();
        var f = x -> new Lista<Persona>[2];
        var g = x -> new Lista<Persona>[]{};
        var h = x -> new int[1][y][2];
        var i = x -> new int[][]{{1, 2}, {}, {y},};
        var j = x -> new T[y];
        var k = x -> new T[]{y, z};
        var l = x -> new Persona[3];
        var m = x -> new Persona[][]{{null}};
        var n = x -> new Persona().campo[0];
    }

    void parentesis() {
        var a = x -> (y);
        var b = x -> (y).campo;
        var c = x -> (y)[0];
        var d = x -> (y) + 1;
        var e = x -> (y.campo);
        var f = x -> (y(1));
        var g = x -> (y[0]);
        var h = x -> (y + 1);
        var i = x -> (y = 1);
        var j = x -> (y ? 1 : 2);
        var k = x -> (y++);
        var l = x -> (y -> y);
        var m = x -> (-y);
        var n = x -> (1 + y);
        var o = x -> ("texto");
        var p = x -> (new Persona());
        var q = x -> (Fabrica.crear());
        var r = x -> ((y));
        var s = x -> ((y) -> y);
        var t = x -> (() -> 1);
        var u = x -> ((a, b) -> a);
    }

    void anidadas() {
        var a = x -> y -> x;
        var b = x -> (y) -> x;
        var c = x -> () -> x;
        var d = x -> (y, z) -> y;
        var e = () -> (y) -> y;
        var f = (a, b) -> (c) -> () -> a;
        var g = x -> metodo(y -> y, z -> z);
    }
}
