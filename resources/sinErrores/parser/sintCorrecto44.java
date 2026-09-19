///[SinErrores]
// this junto a una lambda pero fuera de su cuerpo: el cuerpo termina donde
// termina la expresion, asi que el this que sigue pertenece a la expresion externa.

class ThisFueraDelCuerpo {

    void m() {
        metodo(x -> x, this);
        metodo((x) -> x, this, () -> 1);
        metodo((a, b) -> a, this.campo);
        var a = cond ? x -> 1 : this;
        var b = cond ? this : x -> 1;
        var c = (x -> 1).metodo(this);
        var d = ((x) -> x)[this.indice];
        this.campo = x -> x;
        this.metodo(x -> x).otro(this);
        new Persona(this, x -> x);
        Fabrica.crear(x -> x, this);
        var e = new int[]{x -> 1, this};
        var f = this;
        return x -> x;
    }

    void n() {
        var g = (x -> x);
        var h = x -> y -> z -> x;
        var i = () -> () -> 1;
        this.a = this.b = x -> x;
    }
}
