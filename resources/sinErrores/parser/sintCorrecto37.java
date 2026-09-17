///[SinErrores]
// Operadores: binarios, unarios, postfijos, ternario y asignacion

class Operadores {

    static void binarios() {
        var a = 1 + 2;
        var b = 1 - 2;
        var c = 1 * 2;
        var d = 1 / 2;
        var e = 1 % 2;
        var f = 1 < 2;
        var g = 1 > 2;
        var h = 1 <= 2;
        var i = 1 >= 2;
        var j = 1 == 2;
        var k = 1 != 2;
        var l = true && false;
        var m = true || false;
        var n = 1 + 2 - 3 * 4 / 5 % 6;
        var o = 1 < 2 && 3 > 4 || 5 <= 6 && 7 >= 8;
        var p = 1 == 2 != 3;
    }

    static void unarios() {
        var a = -1;
        var b = +1;
        var c = !flag;
        var d = -x;
        var e = !this.campo;
        var f = -metodo();
        var g = -arreglo[0];
        var h = -(1 + 2);
        var i = 1 + -2;
        var j = 1 - +2;
        var k = !flag && !otro;
    }

    static void postfijos() {
        contador++;
        contador--;
        this.contador++;
        this.campo.interno--;
        arreglo[0]++;
        matriz[0][1]--;
        Fabrica.crear().valor++;
        var a = contador++;
        var b = contador-- + 1;
        var c = -contador++;
        var d = (contador)++;
        var e = arreglo[0]++ + matriz[1][2]--;
    }

    static void ternario() {
        var a = flag ? 1 : 2;
        var b = flag ? x : y;
        var c = (edad >= 18) ? true : false;
        var d = a1 ? b1 : c1 ? d1 : e1;
        var e = a1 ? b1 ? c1 : d1 : e1;
        var f = flag ? metodo() : Fabrica.crear();
        var g = flag ? new Persona() : null;
        var h = flag ? x++ : y--;
        var i = 1 + (flag ? 2 : 3) * 4;
        metodo(flag ? 1 : 2);
        campo = flag ? 1 : 2;
    }

    static void asignacion() {
        a = 1;
        a = b;
        a = b = c;
        a = b = c = d;
        this.campo = 1;
        arreglo[0] = 1;
        matriz[0][1] = 1;
        this.campo.interno = 1;
        a = flag ? 1 : 2;
        a = b = flag ? 1 : 2;
        a = x -> x;
        a = 1 + 2 * 3;
    }
}
