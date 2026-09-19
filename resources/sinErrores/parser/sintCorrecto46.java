///[SinErrores]
// Operandos despues de un operador: la jerarquia SinLambda admite todas las formas
// de operando salvo la lambda. Una lambda entre parentesis sigue siendo valida.

class OperandosSinLambda {

    void m() {
        var a = 1 + "texto";
        var b = 1 + y;
        var c = 1 + y();
        var d = 1 + y.campo[0];
        var e = 1 + new Persona();
        var f = 1 + Fabrica.crear();
        var g = 1 + (y);
        var h = 1 + (y -> y);
        var i = 1 + ((y) -> y);
        var j = -y + !z;
        var k = -"texto";
        var l = -new Persona();
        var m = -Fabrica.crear();
        var n = -(y -> y);
        var o = -this;
        var p = 1 + this;
        -y;
        !(z);
        (y).metodo();
        (y) + 1;
    }
}
