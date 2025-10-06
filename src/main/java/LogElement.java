public class LogElement {
    private String path;
    private int codeLine;
    private LogLevel logLevel;
    private String code;

    public LogElement(){}

    public LogElement(String path, int codeLine, LogLevel logLevel, String code) {
        this.path = path;
        this.codeLine = codeLine;
        this.logLevel = logLevel;
        this.code = code;
    }

    public String getPath() {
        return path;
    }
    public void setPath(String path) {
        this.path = path;
    }
    public int getCodeLine() {
        return codeLine;
    }
    public void setCodeLine(int codeLine) {
        this.codeLine = codeLine;
    }
    public LogLevel getLogLevel() {
        return logLevel;
    }
    public void setLogLevel(LogLevel logLevel) {
        this.logLevel = logLevel;
    }
    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }

    @Override
    public String toString() {
        return "LogElement{" +
                "path='" + path + '\'' +
                ", codeLine=" + codeLine +
                ", logLevel=" + logLevel +
                ", code='" + code + '\'' +
                '}';
    }
}



