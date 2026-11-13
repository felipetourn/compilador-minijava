package generation;

import java.io.*;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import compiler.Main;
import org.hamcrest.CoreMatchers;
import org.junit.After;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class TesterDeCasosConErrores {
    
    private static final Main init = null;
    
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private static final String testFilesDirectoryPath = "resources/conErrores/generation/";
    private static final String generatedFilesDirectoryPath = "target/generation/";
    private boolean fullCompilerOuputPrintingInEachTest = true;
     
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
    
    public TesterDeCasosConErrores(String input){
        this.input = input;
    }
       
        
    @Test
    public void test1() {
        probarFallo(input);
    }

    private void probarFallo(String name) {
        String testCaseFilePath = testFilesDirectoryPath+name;
        String errorCode = getErrorCode(testCaseFilePath);
        new File(generatedFilesDirectoryPath).mkdirs();
        String[] args = {testCaseFilePath, generatedFilesDirectoryPath + "[" + name + "].out"};
        init.main(args);

        if(fullCompilerOuputPrintingInEachTest){
            System.setOut(originalOut);
            System.out.println(outContent.toString());
        }

        assertThat("No se encontro el codigo: " + errorCode,  outContent.toString(), CoreMatchers.containsString(errorCode));
    }


    String getErrorCode(String testCaseFilePath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(testCaseFilePath))) {
            Matcher matcher = Pattern.compile("\\[Error:.*?\\|\\d+\\]").matcher(reader.readLine());
            if(matcher.find()){
                return matcher.group();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        throw new IllegalStateException("No error code in the first line of " + testCaseFilePath);
    }





    

    
    
    
    
}
