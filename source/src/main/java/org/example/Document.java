package org.example;

import org.tartarus.snowball.ext.EnglishStemmer;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Document {
    private BufferedReader document;
    private String name;
    private int number_of_doc;
    private Map<String , Word> words;
    private Set<String> stopWord;
    EnglishStemmer stemmer;

    public Document(String name , int number_of_doc , BufferedReader document) {
        init_stopWord();
        this.name = name;
        this.number_of_doc = number_of_doc;
        this.document = document;
        this.words = new HashMap<>();
        stemmer = new EnglishStemmer();
    }
    public Document(String name , BufferedReader document){
        init_stopWord();
        this.name = name;
        this.number_of_doc = 0;
        this.document = document;
        this.words = new HashMap<>();
        stemmer = new EnglishStemmer();
    }

    private void init_stopWord(){
        stopWord = new HashSet<>();

        try (InputStream inputStream = Main.class.getClassLoader().getResourceAsStream("stopword/stopword.txt");
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

            String line;
            while ((line = reader.readLine()) != null) {
                stopWord.add(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void tokenization()throws IOException {

            String line;
            while ((line = document.readLine()) != null) {

                String[] words_list = line.split("[\\s.,;:!?()\\[\\]{}\"]+");

                for (String term : words_list) {
                    term = term.toLowerCase();
                    if (!term.trim().isEmpty()) {
                        if ((term.length() > 2) && !stopWord.contains(term)){
                            //start stemmer
                            stemmer.setCurrent(term);
                            stemmer.stem();
                            term = stemmer.getCurrent();
                            //end stemmer
                            Word word = new Word(term);
                            if (!words.containsKey(term)) {
                                words.put(term , word);
                            }
                            else {
                                word = words.get(term);
                                word.counter();
                            }
                        }
                    }
                }
            }

        for (Word term : words.values()){
            term.tf_calculation();
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Map<String, Word> getWords() {
        return words;
    }

    public int getNumber_of_doc() {
        return number_of_doc;
    }

    public void setWords(Map<String, Word> words) {
        this.words = words;
    }
}
