///[SinErrores]
// Equivalencia de las tres jerarquias de expresion.
// Cada expresion aparece en las tres posiciones donde la gramatica usa una
// jerarquia distinta: completa (var x = E), SinIdMetVar (var x = (E)) y
// SinIdClase (E como sentencia). Si alguna divergiera, este archivo falla.
// Excepcion: una lambda no puede iniciar una sentencia, por eso las tres
// lambdas no aparecen en comoSentencia (ver sintError87).
// Tampoco aparece la asignacion en completa: el valor de var no admite
// una asignacion sin parentesis (ver sintError148).

class Equivalencia {

    static void completa() {
        var a = 1 + 2;
        var b = -x;
        var c = !flag;
        var d = this;
        var e = this.campo.interno;
        var f = "texto";
        var g = null;
        var h = true && false;
        var i = new Persona();
        var j = new Persona().campo;
        var k = new int[]{1, 2};
        var l = new int[]{1, 2}[0];
        var m = Fabrica.crear();
        var n = Fabrica.crear().campo[0];
        var o = variable;
        var p = variable.campo;
        var q = variable[0];
        var r = variable();
        var t = variable ? a1 : b1;
        var u = variable++;
        var v = variable -> variable;
        var w = (z1) -> z1;
        var x1 = (z1, z2) -> z1;
        var y1 = a1 + b1 * c1;
        var z3 = a1 < b1;
        var a2 = variable.campo[0].metodo()++;
    }

    static void parentizada() {
        var a = (1 + 2);
        var b = (-x);
        var c = (!flag);
        var d = (this);
        var e = (this.campo.interno);
        var f = ("texto");
        var g = (null);
        var h = (true && false);
        var i = (new Persona());
        var j = (new Persona().campo);
        var k = (new int[]{1, 2});
        var l = (new int[]{1, 2}[0]);
        var m = (Fabrica.crear());
        var n = (Fabrica.crear().campo[0]);
        var o = (variable);
        var p = (variable.campo);
        var q = (variable[0]);
        var r = (variable());
        var s = (variable = 1);
        var t = (variable ? a1 : b1);
        var u = (variable++);
        var v = (variable -> variable);
        var w = ((z1) -> z1);
        var x1 = ((z1, z2) -> z1);
        var y1 = (a1 + b1 * c1);
        var z3 = (a1 < b1);
        var a2 = (variable.campo[0].metodo()++);
    }

    static void comoSentencia() {
        1 + 2;
        -x;
        !flag;
        this;
        this.campo.interno;
        "texto";
        null;
        true && false;
        new Persona();
        new Persona().campo;
        new int[]{1, 2};
        new int[]{1, 2}[0];
        Fabrica.crear();
        Fabrica.crear().campo[0];
        variable;
        variable.campo;
        variable[0];
        variable();
        variable = 1;
        variable ? a1 : b1;
        variable++;
        a1 + b1 * c1;
        a1 < b1;
        variable.campo[0].metodo()++;
    }
}
