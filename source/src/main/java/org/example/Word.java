package org.example;

import java.util.Objects;

public class Word {

    private String word;
    private int number;
    private double tf;

    private double tf_idf;

    public Word(String word) {
        this.word = word;
        this.number = 1;
    }

    // function:

    public void counter(){
        this.number++;
    }

    public void tf_calculation() {
        this.tf = 1 + Math.log10(this.number);
    }

    public void tfidf_calculation(double idf){
            this.tf_idf = tf * idf;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Word word1 = (Word) o;
        return Objects.equals(word, word1.getWord());
    }

    @Override
    public int hashCode() {
        return Objects.hash(word);
    }


    public String getWord() {
        return word;
    }

    public int getNumber() {
        return number;
    }

    public double getTf() {
        return this.tf;
    }


    public double getTf_idf() {
        return tf_idf;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public void setNumber(int number) {
        this.number = number;
    }
}
