package generation;

import compiler.Main;
import compiler.entity.Token;
import compiler.entity.ast.Chainable;
import compiler.entity.ast.Declarator;
import compiler.entity.ast.ForEach;
import compiler.entity.ast.VarAccess;
import compiler.entity.ast.VarLocalDeclaration;
import compiler.entity.symbolTable.AttributeST;
import compiler.entity.symbolTable.ClassST;
import compiler.entity.symbolTable.ConstructorST;
import compiler.entity.symbolTable.DefinedTypeST;
import compiler.entity.symbolTable.LocalVariableST;
import compiler.entity.symbolTable.MethodST;
import compiler.entity.symbolTable.ParameterST;
import compiler.entity.symbolTable.UnitST;
import compiler.entity.symbolTable.VariableST;
import compiler.semantic.SymbolTable;
import org.hamcrest.CoreMatchers;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;
import scala.Option;
import scala.Product;
import scala.jdk.javaapi.CollectionConverters;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;


@RunWith(Parameterized.class)
public class TesterDeOffsets {

    private static final String msgExito = "[SinErrores]";
    private static final String testFilesDirectoryPath = "resources/sinErrores/offsets/";

    private static final Main init = null;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;


    @Before
    public  void setUpClass() {
        System.setOut(new PrintStream(outContent));
    }

    @After
    public  void tearDownClass() {
        System.setOut(originalOut);
    }

    @Parameters(name = "{0}")
    public static Iterable<? extends Object> data() {
        File folder = new File(testFilesDirectoryPath);
        ArrayList<String> names = new ArrayList();
        for(File f: folder.listFiles()){
            names.add(f.getName());
        }
        names.sort(String::compareTo);
        return names;

    }

    private String input;

    public TesterDeOffsets(String input){
        this.input = input;
    }



    @Test
    public void testIterado() {
        probarOffsets(input);
    }


    void probarOffsets(String name){
        String path = testFilesDirectoryPath+name;
        String[] args = {path};
        init.main(args);

        System.setOut(originalOut);
        System.out.println(outContent.toString());

        assertThat("Mensaje Incorrecto en: " + path,  outContent.toString(), CoreMatchers.containsString(msgExito));

        for(String expected: getExpectedValues(path)){
            String[] parts = expected.split("=");
            String key = parts[0].trim();
            if(key.contains("@")){
                assertEquals("Variable incorrecta en " + key + " en: " + path, parts[1].trim(), actualVariable(key));
            }
            else{
                int expectedValue = Integer.parseInt(parts[1].trim());
                assertEquals("Valor incorrecto de " + key + " en: " + path, expectedValue, actualValue(key));
            }
        }
    }

    int actualValue(String key) {
        if(key.endsWith("#")){
            return findClass(key.substring(0, key.length() - 1)).methodCount();
        }
        String[] parts = key.split("\\.");
        ClassST classST = findClass(parts[0]);
        if(parts.length == 1){
            return classST.attributeCount();
        }
        if(parts.length == 3){
            UnitST unitST = findUnit(classST, parts[1], key);
            for(ParameterST p: CollectionConverters.asJava(unitST.parameters())){
                if(p.name().equals(parts[2])){
                    return p.offset();
                }
            }
            fail("No existe el parametro " + key);
        }
        if(parts[1].contains("/")){
            String[] method = parts[1].split("/");
            Option<MethodST> methodST = classST.findMethod(method[0], Integer.parseInt(method[1]));
            if(methodST.isEmpty()){
                fail("No existe el metodo " + key);
            }
            return methodST.get().offset();
        }
        Option<AttributeST> attribute = classST.findAttribute(parts[1]);
        if(attribute.isEmpty()){
            fail("No existe el atributo " + key);
        }
        return attribute.get().offset();
    }

    String actualVariable(String key) {
        String[] parts = key.split("@");
        String[] unit = parts[0].split("\\.");
        String[] target = parts[1].split(":");
        UnitST unitST = findUnit(findClass(unit[0]), unit[1], key);
        List<String> found = new ArrayList<>();
        collectVariables(unitST.body().get(), target[0], Integer.parseInt(target[1]), found);
        if(found.isEmpty()){
            fail("No hay declaraciones ni usos de " + key);
        }
        for(String f: found){
            if(!f.equals(found.get(0))){
                fail("Las ocurrencias de " + key + " resuelven a variables distintas: " + found);
            }
        }
        return found.get(0);
    }

    void collectVariables(Object node, String name, int line, List<String> found) {
        if(node instanceof VarAccess v && matches(v.token(), name, line)){
            found.add(describe(v.variable()));
        }
        if(node instanceof VarLocalDeclaration v && matches(v.id(), name, line)){
            found.add(describe(v.localVariable()));
        }
        if(node instanceof Declarator d && matches(d.token(), name, line)){
            found.add(describe(d.localVariable()));
        }
        if(node instanceof ForEach f && matches(f.id(), name, line)){
            found.add(describe(f.localVariable()));
        }
        if(node instanceof Chainable c){
            collectVariables(c.chain(), name, line, found);
        }
        if(node instanceof Product p && !(node instanceof Token)){
            scala.collection.Iterator<Object> children = p.productIterator();
            while(children.hasNext()){
                collectVariables(children.next(), name, line, found);
            }
        }
    }

    boolean matches(Token token, String name, int line) {
        return token.lexeme().equals(name) && token.line() == line;
    }

    String describe(Option<? extends VariableST> variable) {
        if(variable.isEmpty()){
            return "sin resolver";
        }
        VariableST v = variable.get();
        if(v instanceof AttributeST a){
            return "A" + a.offset();
        }
        if(v instanceof ParameterST p){
            return "P" + p.offset();
        }
        return "L" + ((LocalVariableST) v).offset();
    }

    UnitST findUnit(ClassST classST, String unit, String key) {
        String[] parts = unit.split("/");
        int arity = Integer.parseInt(parts[1]);
        if(parts[0].equals(classST.name())){
            Option<ConstructorST> constructor = classST.findConstructor(arity);
            if(constructor.isEmpty()){
                fail("No existe el constructor " + key);
            }
            return constructor.get();
        }
        Option<MethodST> method = classST.findMethod(parts[0], arity);
        if(method.isEmpty()){
            fail("No existe el metodo " + key);
        }
        return method.get();
    }

    ClassST findClass(String name) {
        Option<DefinedTypeST> definedType = SymbolTable.instance().findType(name);
        if(definedType.isEmpty() || !(definedType.get() instanceof ClassST)){
            fail("No existe la clase " + name);
        }
        return (ClassST) definedType.get();
    }

    String[] getExpectedValues(String path)  {
        String lineWithTheCode = null;
        try {
            lineWithTheCode = (new BufferedReader(new FileReader(path))).readLine();
        } catch (IOException e) {
            e.printStackTrace();
        }

        lineWithTheCode = lineWithTheCode.substring(3);
        String[] codeAlternatives = lineWithTheCode.split("&");
        return codeAlternatives;
    }

}
