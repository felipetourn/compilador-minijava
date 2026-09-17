///[SinErrores]
// Referencias: encadenamiento de campos, metodos y accesos a arreglo

class Referencias {

    static void primarios() {
        var a = this;
        var b = "texto";
        var c = variable;
        var d = metodo();
        var e = metodo(1, 2);
        var f = new Persona();
        var g = new Persona(1);
        var h = Fabrica.crear();
        var i = Fabrica.crear(1, 2);
        var j = (x);
    }

    static void encadenadas() {
        var a = this.campo;
        var b = this.campo.interno;
        var c = this.metodo();
        var d = this.metodo().otro();
        var e = variable.campo;
        var f = variable.metodo();
        var g = variable.campo.metodo().otro;
        var h = Fabrica.crear().campo;
        var i = Fabrica.crear().metodo().campo.otro();
        var j = new Persona().campo;
        var k = new Persona().metodo();
        var l = (x).campo.metodo();
    }

    static void conArreglos() {
        var a = arreglo[0];
        var b = matriz[0][1];
        var c = this.arreglo[0];
        var d = this.matriz[0][1].campo;
        var e = metodo()[0];
        var f = Fabrica.crear()[0];
        var g = arreglo[metodo()];
        var h = arreglo[i + 1];
        var i1 = arreglo[flag ? 0 : 1];
        var j = this.lista.obtener(0)[1].metodo()[2].campo;
        var k = new int[]{ 1, 2 }[0];
    }

    static void comoSentencia() {
        metodo();
        this.metodo();
        variable.metodo();
        Fabrica.crear();
        Fabrica.crear().iniciar();
        Fabrica.crear().campo.otro[0].metodo();
        this.lista.primero().siguiente().valor++;
        variable.campo = 1;
        this.matriz[0][1] = 2;
        Fabrica.crear().campo = 3;
    }
}
