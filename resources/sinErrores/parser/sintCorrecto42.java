///[SinErrores]
// Frontera idClase: declaracion, llamada estatica y expresion comparten prefijo.
// Ejercita <RestoSentIdClase> y <RestoForIdClase> en todas sus ramas.

class Frontera<T> {

    static void declaracionesQueEmpiezanConIdClase() {
        Persona a;
        Persona b = null;
        Persona c, d, e;
        Persona[] f;
        Persona[][] g = null;
        Lista<Persona> h;
        Lista<Persona> i = null, j;
        Caja<Lista<Persona>> k;
        Caja<Lista<T>>[] l;
        Lista<T> m = null;
    }

    static void llamadasEstaticasQueEmpiezanConIdClase() {
        Fabrica.crear();
        Fabrica.crear(1, 2);
        Fabrica.crear().iniciar();
        Fabrica.crear().campo;
        Fabrica.crear()[0];
        Fabrica.crear().campo[0].metodo();
        Fabrica.crear().campo++;
        Fabrica.crear() + 1;
        Fabrica.crear() < 2;
        Fabrica.crear() = 1;
        Fabrica.crear() ? a : b;
        Fabrica.crear().campo = 2;
        Fabrica.crear().campo[0] = 3;
    }

    static void mismaFronteraEnFor() {
        for (Persona p; flag;) ;
        for (Persona p = null; flag;) ;
        for (Persona p : gente) ;
        for (Persona[] p : grupos) ;
        for (Lista<Persona> p : listas) ;
        for (Caja<Lista<T>> p = null; flag;) ;
        for (Fabrica.crear(); flag;) ;
        for (Fabrica.crear().iniciar(); flag;) ;
        for (Fabrica.crear() + 1; flag;) ;
        for (Fabrica.crear().campo = 1; flag; Fabrica.crear()) ;
    }

    // La misma frontera dentro de un atributo inicializado
    Persona atributo = null;
    Lista<Persona> generico = new Lista<>();
    Persona[] arreglo = new Persona[]{ null, };
}

class Persona {
}

class Lista<T> {
}
