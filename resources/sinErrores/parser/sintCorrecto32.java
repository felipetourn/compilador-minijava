///[SinErrores]
// For: todas las combinaciones de separadores, tipos y cuerpos

class Fors {

    static void clasicoSeparadores() {
        for (;;) ;
        for (; flag;) ;
        for (;; contador++) ;
        for (; flag; contador++) ;
        for (i = 0;;) ;
        for (i = 0; flag;) ;
        for (i = 0;; contador++) ;
        for (i = 0; flag; contador++) ;
    }

    static void clasicoInicializadores() {
        for (var i = 0; i < 10; i++) ;
        for (int i = 0; i < 10; i++) ;
        for (int i; i < 10; i++) ;
        for (boolean b = true; b;) ;
        for (char c = 'a'; flag;) ;
        for (float f = 1.5f; flag;) ;
        for (double d = 2.5; flag;) ;
        for (Persona p = null; flag;) ;
        for (Lista<Persona> l = null; flag;) ;
        for (Caja<Lista<T>> c = null; flag;) ;
        for (T t; flag;) ;
        for (T t = null; flag;) ;
        for (int[] a; flag;) ;
        for (int[][] m = null; flag;) ;
        for (Persona[] ps; flag;) ;
        for (x = 1; flag;) ;
        for (metodo(); flag;) ;
        for (Fabrica.crear(); flag;) ;
        for (this.campo = 1; flag;) ;
        for (x++; flag;) ;
    }

    static void iteradores() {
        for (var x : lista) ;
        for (int x : numeros) ;
        for (boolean b : flags) ;
        for (char c : letras) ;
        for (float f : pesos) ;
        for (double d : alturas) ;
        for (Persona p : gente) ;
        for (Lista<Persona> l : listas) ;
        for (Caja<Lista<T>> c : cajas) ;
        for (T t : genericos) ;
        for (int[] fila : matriz) ;
        for (Persona[] grupo : grupos) ;
        for (var x : this.lista) ;
        for (var x : Fabrica.crear()) ;
        for (var x : new int[]{1, 2}) ;
    }

    static void cuerpos() {
        for (;;) ;
        for (;;) contador++;
        for (;;) { }
        for (;;) { contador++; }
        for (;;) if (flag) contador++;
        for (;;) while (flag) ;
        for (;;) for (;;) ;
        for (var i = 0; i < 3; i++) for (var j = 0; j < 3; j++) contador++;
        for (var x : lista) for (var y : x) { contador++; }
    }
}
