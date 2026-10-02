package semantic;

import java.io.*;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import compiler.Main;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class TesterDeMultiDeteccion {

    private static final Main init = null;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private static final String testFilesDirectoryPath = "resources/conErrores/semanticMulti/";
    private boolean fullCompilerOuputPrintingInEachTest = true;

    @Before
    public void setUpClass() {
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void tearDownClass() {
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

    public TesterDeMultiDeteccion(String input){
        this.input = input;
    }

    @Test
    public void test1() {
        probarFallos(input);
    }

    private void probarFallos(String name) {
        String testCaseFilePath = testFilesDirectoryPath + name;
        ArrayList<String> errorCodes = getErrorCodes(testCaseFilePath);
        String[] args = {testCaseFilePath};
        init.main(args);

        if(fullCompilerOuputPrintingInEachTest){
            System.setOut(originalOut);
            System.out.println(outContent.toString());
        }

        String output = outContent.toString();
        int from = 0;
        for(String errorCode: errorCodes){
            int found = output.indexOf(errorCode, from);
            assertTrue("No se encontro el codigo (en orden): " + errorCode, found >= 0);
            from = found + errorCode.length();
        }
        assertTrue("Se reportaron mas errores que los esperados", output.indexOf("[Error:", from) < 0);
    }

    ArrayList<String> getErrorCodes(String testCaseFilePath) {
        ArrayList<String> codes = new ArrayList();
        try (BufferedReader reader = new BufferedReader(new FileReader(testCaseFilePath))) {
            Matcher matcher = Pattern.compile("\\[Error:[^|\\]]*\\|\\d+\\]").matcher(reader.readLine());
            while(matcher.find()){
                codes.add(matcher.group());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return codes;
    }
}
