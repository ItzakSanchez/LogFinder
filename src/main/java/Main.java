import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        Main engine = new Main();
        engine.run(""); //YOUR ROOT PATH HERE
    }


    public void run(String originalPath) throws Exception {
        Paths.get("");

        Path rootPath  = Paths.get(originalPath);
        logger.info("Gathering files from {}",rootPath.toString());

        List<Path> javaFiles;
        List<LogElement> logList = new ArrayList<>();

        //Gather and filter java files
        try (Stream<Path> pathStream = Files.walk(rootPath)) {
            javaFiles = pathStream
                    .filter(path -> path.toString().endsWith(".java"))
                    .collect(Collectors.toList());
            logger.info("Found {} java files", javaFiles.size());
        }
        catch (Exception e) {
            logger.error("Error:{}", e.getMessage());
            throw new Exception(e.getMessage());
        }

        //Read each java file
        logger.info("Reading files");

        for(Path path: javaFiles){
            try (FileReader fileReader = new FileReader(path.toString())) {
                BufferedReader br = new BufferedReader(fileReader);

                String line;
                int lineNumber = 0;
                //Read each line
                while((line = br.readLine()) != null){
                    line = line.trim();
                    lineNumber ++;

                    if (line.contains(".trace(")){
                        logList.add(new LogElement(path.toString(),lineNumber,LogLevel.TRACE,line));
                    }
                    if (line.contains(".debug(")){
                        logList.add(new LogElement(path.toString(),lineNumber,LogLevel.DEBUG,line));
                    }
                    if (line.contains(".info(")){
                        logList.add(new LogElement(path.toString(),lineNumber,LogLevel.INFO,line));
                    }
                    if (line.contains(".warn(")){
                        logList.add(new LogElement(path.toString(),lineNumber,LogLevel.WARN,line));
                    }
                    if (line.contains(".error(")){
                        logList.add(new LogElement(path.toString(),lineNumber,LogLevel.ERROR,line));
                    }
                    if (line.contains(".startDebug(")){
                        logList.add(new LogElement(path.toString(),lineNumber,LogLevel.START_DEBUG,line));
                    }
                    if (line.contains(".finishDebug(")){
                        logList.add(new LogElement(path.toString(),lineNumber,LogLevel.FINISH_DEBUG,line));
                    }
                    if (line.contains(".startInfo(")){
                        logList.add(new LogElement(path.toString(),lineNumber,LogLevel.START_INFO,line));
                    }
                    if (line.contains(".finishInfo(")){
                        logList.add(new LogElement(path.toString(),lineNumber,LogLevel.FINISH_INFO,line));
                    }
                }
            }
        }

        Workbook workbook = new XSSFWorkbook();
        logger.info("Creating Exel file");

        //INFO SHEET
        Sheet infoSheet = workbook.createSheet("Info");

        Row row0 = infoSheet.createRow(0);
        row0.createCell(0).setCellValue("Root Path");
        row0.createCell(1).setCellValue("Date Time");
        row0.createCell(2).setCellValue("Java files found");
        row0.createCell(3).setCellValue("Logs found");

        //VALUES
        Row row1 = infoSheet.createRow(1);
        row1.createCell(0).setCellValue(rootPath.toString());
        row1.createCell(1).setCellValue(LocalDateTime.now().toString());
        row1.createCell(2).setCellValue(javaFiles.size());
        row1.createCell(3).setCellValue(logList.size());

        //DATA SHEET
        Sheet data  = workbook.createSheet("Logs");
        Row row = data.createRow(0);
        row.createCell(0).setCellValue("Path");
        row.createCell(1).setCellValue("# Code line");
        row.createCell(2).setCellValue("Code");
        row.createCell(3).setCellValue("Current log level");
        row.createCell(4).setCellValue("New log level");

            logger.info("Filling out Excel file");

        for(int i = 0; i<logList.size(); i++){
            Row dataRow = data.createRow(i+1);
            dataRow.createCell(0).setCellValue(logList.get(i).getPath());
            dataRow.createCell(1).setCellValue(logList.get(i).getCodeLine());
            dataRow.createCell(2).setCellValue(logList.get(i).getCode());
            dataRow.createCell(3).setCellValue(logList.get(i).getLogLevel().name());
        }

        // Save Excel file
        try (FileOutputStream fileOut = new FileOutputStream(new File("output\\logs_"+ System.currentTimeMillis() +".xlsx"))) {
            workbook.write(fileOut);
            logger.info("Excel file saved!");
        } catch (IOException e) {
            e.printStackTrace();
            logger.error("Error:{}", e.getMessage());
        } finally {
            try {
                workbook.close();
            } catch (IOException e) {
                logger.error("Error:{}", e.getMessage());
                e.printStackTrace();
            }
        }
    }
}