///[Error:y|5]
// Declaraciones locales mal formadas
class Clase1 {
    void faltaSeparador() {
        int x y;
    }
    void varSinInicializador() {
        var z;
    }
    void identificadorInvalido() {
        int 5;
    }
    void inicializacionVacia() {
        var w = ;
    }
    void comaFinal() {
        int a, b, ;
    }
    void tipoSinIdentificador() {
        int ;
    }
    void varConTipo() {
        var int x = 1;
    }
    void dimensionConTamanioEnTipo() {
        int[3] a;
    }
}
