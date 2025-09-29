package org.example;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.tartarus.snowball.ext.EnglishStemmer;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    public class ConsoleColor {
        // ANSI کدهای رنگ
        public static final String RESET = "\u001B[0m";

        public static final String BLACK = "\u001B[30m";
        public static final String RED = "\u001B[31m";
        public static final String GREEN = "\u001B[32m";
        public static final String YELLOW = "\u001B[33m";
        public static final String BLUE = "\u001B[34m";
        public static final String PURPLE = "\u001B[35m";
        public static final String CYAN = "\u001B[36m";
        public static final String WHITE = "\u001B[37m";

        public static void setTextColor(String colorCode) {
            System.out.print(colorCode);
        }

        public static void resetColor() {
            System.out.print(RESET);
        }
    }

    private static Thread thread;
    private static final String PREFIX_PATH = "src/main/resources/documents/";
    private static volatile boolean running = false;
    private static Map<String, Term> termMap = new HashMap<>();
    private static ArrayList<Document> documentArrayList = new ArrayList<>();
    private static EnglishStemmer stemmer = new EnglishStemmer();
    private static PriorityQueue<Pair> maxHeap_priorityDoc;

    public static void main(String[] args) throws IOException {

        //start

        Scanner scanner = new Scanner(System.in);
        boolean save = false;


        String temp = "";
        do {
            System.out.print("Save To Exel(y/n)\n>> ");
            temp = scanner.next();
            temp = temp.toLowerCase();
            clearConsole();
        } while (!temp.equals("y") && !temp.equals("n"));
        save = temp.equals("y") ? true : false;
        startTokenize(save);
        String ps1 = "(b,q,t)Enter Term!\n>> ";
        boolean flag = false; // {true:q , false:t}
        while (true) {
            System.out.print(ps1);
            String input_user = scanner.nextLine();
//            clearConsole();
            input_user = input_user.toLowerCase();
            System.out.println("length: " + input_user.length() + " input_user: " + input_user);
            if (input_user.length() == 1) {
                if (input_user.equals("b")) break;
                else if (input_user.equals("q")) {
                        ps1 = "(b,q,t)Enter Query!\n>> ";
                        flag = true;
                } else if (input_user.equals("t")) {
                        ps1 = ps1 = "(b,q,t)Enter Term!\n>> ";
                        flag = false;
                }
            } else {
                if (!flag) {
                    //start stemmer
                    stemmer.setCurrent(input_user);
                    stemmer.stem();
                    input_user = stemmer.getCurrent();
                    //end stemmer
                    ArrayList<Document> response = searchDoc(input_user);
                    int countResult = 0;
                    System.out.println("Term: " + input_user);
                    ConsoleColor.setTextColor(ConsoleColor.PURPLE);
                    System.out.printf("%-35s | %-10s | %-10s%n", "Document", "TF", "TF-IDF");
                    System.out.println("=".repeat(65));
                    ConsoleColor.setTextColor(ConsoleColor.BLUE);
                    if (!response.isEmpty()) {
                        for (Document document : response) {
                            Map<String, Word> wordMap = document.getWords();
                            System.out.printf("%-35s | %-10.6f | %-10.6f%n", document.getName(), wordMap.get(input_user).getTf(), wordMap.get(input_user).getTf_idf());
                            countResult++;
                        }
                        ConsoleColor.setTextColor(ConsoleColor.YELLOW);
                        System.out.println("IDF: " + termMap.get(input_user).getIdf() + " | Number Of Result: " + countResult);
                        ConsoleColor.resetColor();
                    } else {
                        ConsoleColor.setTextColor(ConsoleColor.RED);
                        System.out.println("Not Find" + " | Number Of Result: " + countResult);
                        ConsoleColor.resetColor();
                    }
                    System.out.println( "flag : " + flag);
                    System.out.println("----------------------------------------------------------------");
                }else {
                    BufferedReader reader = new BufferedReader(new StringReader(input_user));
                    Document query = new Document("query" , reader);
                    query.tokenization();
                    Set<Word> queryWords = new HashSet(query.getWords().values());
                    calculate_cosine_similarity(queryWords);
                    printPriorityDoc();
                    System.out.println(input_user);
                    System.out.println("----------------------------------------------------------------");
                }
            }

        }


        System.out.println("end");

        //end

    }

    private static void printPriorityDoc(){
        int rank = 1;
        while (!maxHeap_priorityDoc.isEmpty()){
            Pair pair = maxHeap_priorityDoc.poll();
            Document document = (Document) pair.getValue();
            System.out.println(rank + ")Document (" + document.getName() + ")" + "Cosine Similarity -> "+ pair.getKey());
            rank++;
            if (rank == 21) break;
        }
    }

    private static double calculate_cosine_similarity(Set <Word> queryWords){
        double queryInternalMultiplicationDoc = 0;
        double tf_idf_term_in_other_doc = 0;
        Set<Document> doc_include_termQuery = new HashSet<>();

        // calculate tf-idf for terms in query
        for (Word queryTerm : queryWords){
            double idf = 0;
            if (termMap.containsKey(queryTerm.getWord())){
                idf = termMap.get(queryTerm.getWord()).getIdf();
                for (Document doc : documentArrayList){
                    Map <String , Word> wordMap = new HashMap<>(doc.getWords());
                    if (wordMap.containsKey(queryTerm.getWord())){
                        doc_include_termQuery.add(doc);
                    }
                }
            }
            queryTerm.tfidf_calculation(idf);
        }

        // calculate cosine similarity
        double normQuery = calculate_norm(queryWords);
        maxHeap_priorityDoc = new PriorityQueue<>();
        for (Document doc : doc_include_termQuery){
            queryInternalMultiplicationDoc = calculate_queryInternalMultiplicationDoc(queryWords , doc.getWords());
            double normDoc = calculate_norm(new HashSet<>(doc.getWords().values()));
            double cosine_similarity = queryInternalMultiplicationDoc / (normQuery*normDoc);
            maxHeap_priorityDoc.add(new Pair<Document>(cosine_similarity, doc));
        }


        return 0;
    }

    private static double calculate_queryInternalMultiplicationDoc(Set <Word> queryWords , Map <String,Word> docWords){
        double result = 0;
        for (Word word : queryWords){
            if (docWords.containsKey(word.getWord())) {
                result += word.getTf_idf() * docWords.get(word.getWord()).getTf_idf();
            }
        }
        return result;
    }

    private static double calculate_norm(Set<Word> words){
        double result = 0;
        for (Word word : words){
            result += Math.pow(word.getTf_idf() , 2);
        }
        result = Math.sqrt(result);
        return result;
    }

    private static ArrayList<Document> searchDoc(String word) {
        ArrayList<Document> result = new ArrayList<>();
        for (Document document : documentArrayList) {
            if (document.getWords().containsKey(word)) {
                result.add(document);
            }
        }
        return result;
    }

    private static void report() {
        int total = 0;
        System.out.println("number of word in each documents");
        System.out.printf("%-35s | %-10s%n", "Document", "number of words");
        System.out.println("=".repeat(65));
        for (Document document : documentArrayList) {
            total += document.getWords().size();
            System.out.printf("%-35s | %-10d%n", document.getName(), document.getWords().size());
        }
        System.out.println("total: " + total);
        System.out.println("number of terms: " + termMap.size());
    }
    private static void startTokenize(boolean save) throws IOException {
        // Step -> 1 : creat object documents and added to array list
        startAnimation("Document validation");
        init_Documents();
        stopAnimation();
        // Step -> 2 : start process tokenize in each document & compute TF
        startAnimation("Tokenizing documents");
        tokenizeDocuments();
        stopAnimation();
        // Step -> 3 : ready all term in one collocation & enumeration each term in how many document
        startAnimation("Collecting all the terms in one collection");
        init_termMap();
        stopAnimation();
        // Step -> 4 : compute IDF
        startAnimation("Compute IDF");
        compute_idf();
        stopAnimation();
        // Step -> 5 : compute TF-IDF
        startAnimation("Compute TF-IDF");
        compute_tf_idf();
        stopAnimation();
        // Step -> 6 : inserted to data base
        if (save) {
            startAnimation("Inserted to exel");
            insert_to_exel();
            stopAnimation();
        }
        ConsoleColor.setTextColor(ConsoleColor.CYAN);
        report();
        ConsoleColor.resetColor();
    }


    private static void startAnimation(String message) {
        ConsoleColor.setTextColor(ConsoleColor.GREEN);
        running = true;
        thread = new Thread(() -> {
            String[] dots = {".  ", ".. ", "..."};
            int i = 0;
            while (running) {
                System.out.print("\r" + message + dots[i % dots.length]);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    break;
                }
                i++;
            }
        });
        thread.start();
    }

    private static void stopAnimation() {
        running = false;
        try {
            if (thread != null) {
                thread.join();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.print("\r" + " ".repeat(40) + "\r");
        ConsoleColor.resetColor();
    }

    public static void clearConsole() {
        try {
            if (System.console() != null) {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            } else {
                for (int i = 0; i < 50; i++) {
                    System.out.println();
                }
            }
        } catch (Exception e) {
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }


    private static void init_Documents() throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(PREFIX_PATH + "cran.all.1400.txt")));

        String[] documents = content.split("(?=\\.I \\d+)");

        for (String doc : documents) {
            if (doc.trim().isEmpty()) continue;

            Matcher matcher = Pattern.compile("^\\.I (\\d+)").matcher(doc.trim());
            String docId = matcher.find() ? matcher.group(1) : "Unknown";


            BufferedReader reader = new BufferedReader(new StringReader(doc));
            Document newDocument = new Document("I." + docId, Integer.parseInt(docId), reader);
            documentArrayList.add(newDocument);
        }
    }

    private static void tokenizeDocuments() throws IOException {
        for (Document document : documentArrayList) {
            document.tokenization();
        }
    }

    private static void init_termMap() {
        for (Document document : documentArrayList) {
            Map<String, Word> wordMap = document.getWords();

            for (String word : wordMap.keySet()) {
                if (!termMap.containsKey(word)) {
                    Term newTerm = new Term(word);
                    termMap.put(word, newTerm);
                } else {
                    Term term = termMap.get(word);
                    term.say_term();
                }
            }
        }
    }

    private static void compute_idf() {
        int number_of_doc = documentArrayList.size();
        for (Term term : termMap.values()) {
            term.idf_calculation(number_of_doc);
        }
    }

    private static void compute_tf_idf() {
        for (Document document : documentArrayList) {
            Set<Word> words = new HashSet<>(document.getWords().values());
            for (Word word : words) {
                word.tfidf_calculation(termMap.get(word.getWord()).getIdf());
            }
        }
    }

    private static void insert_to_exel() {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Terms_Data");

        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Term");
        for (Document document : documentArrayList) {
            header.createCell(document.getNumber_of_doc()).setCellValue(document.getName());
        }

        Map<String, Row> rowMap = new HashMap<>();
        int rowNumber = 1;
        for (Document document : documentArrayList) {
            Map<String, Word> wordMap = document.getWords();
            for (String term : wordMap.keySet()) {
                if (!rowMap.containsKey(term)) {
                    Row newRow = sheet.createRow(rowNumber);
                    rowNumber++;
                    newRow.createCell(0).setCellValue(term);
                    newRow.createCell(document.getNumber_of_doc()).setCellValue(wordMap.get(term).getTf_idf());
                    rowMap.put(term, newRow);
                } else {
                    Row lastRow = rowMap.get(term);
                    lastRow.createCell(document.getNumber_of_doc()).setCellValue(wordMap.get(term).getTf_idf());
                }
            }
        }

//        setCellZero(sheet);

        try (FileOutputStream fileOut = new FileOutputStream("output.xlsx")) {
            workbook.write(fileOut);
            System.out.println("Saved Exel File.");
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            workbook.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
