///[SinErrores]
// Creacion e inicializacion de arreglos

class Arreglos {

    int[] campoSimple = new int[3];
    private int[][] campoDoble = new int[]{ 1, 2 };
    public Persona[] campoRef = new Persona[]{ null };

    static void conTamanio() {
        var a = new int[3];
        var b = new int[3][4];
        var c = new int[3][4][5];
        var d = new int[x];
        var e = new int[x + 1];
        var f = new int[metodo()];
        var g = new int[a[0]];
        var h = new Persona[10];
        var i = new Lista<Persona>[2];
        var j = new T[4];
        var k = new boolean[1];
        var l = new char[1];
        var m = new float[1];
        var n = new double[1];
    }

    static void conInicializador() {
        var a = new int[]{};
        var b = new int[]{ 1 };
        var c = new int[]{ 1, 2, 3 };
        var d = new int[]{ 1, };
        var e = new int[]{ 1, 2, };
        var f = new int[]{ 1 + 2, 3 * 4, metodo() };
        var g = new int[]{ x, this.campo, a[0], Fabrica.crear() };
        var h = new Persona[]{ null, null };
        var i = new Persona[]{ new Persona(), new Persona() };
        var j = new T[]{ null };
        var k = new boolean[]{ true, false };
        var l = new char[]{ 'a', 'b' };
        var m = new Lista<Persona>[]{ null };
        var n = new Caja<Lista<T>>[]{ null };
    }

    static void anidados() {
        var a = new int[][]{};
        var b = new int[][]{ {} };
        var c = new int[][]{ { 1, 2 }, { 3, 4 } };
        var d = new int[][]{ { 1 }, {}, { 2, 3, } };
        var e = new int[][][]{ { { 1 } }, { { 2 }, { 3 } } };
        var f = new Persona[][]{ { null }, { null, null } };
        var g = new int[][]{ { metodo(), x + 1 } };
    }

    static void accesos() {
        var a = new int[]{ 1, 2 }[0];
        var b = new int[][]{ { 1 } }[0][0];
        var c = new int[3][4][0];
        matriz[0][1] = 5;
        matriz[i + 1][metodo()] = 5;
        this.campoSimple[0]++;
        lista.obtener(0)[1].usar();
    }
}

class Persona {
}
