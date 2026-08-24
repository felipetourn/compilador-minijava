package sourcemanager;

import java.io.IOException;

public interface DetailedSourceManager extends SourceManager {
    String getCurrentLineText() throws IOException;

    int getColumnNumber();
}
