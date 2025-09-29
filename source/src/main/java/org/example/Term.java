package org.example;

import java.util.Objects;

public class Term {
    private String word;
    private int show_in_how_many_doc;
    private double idf;

    public Term(String word) {
        this.word = word;
        show_in_how_many_doc = 1;
    }

    public void say_term(){
        show_in_how_many_doc++;
    }

    public void idf_calculation(int number_of_doc) {
        this.idf = Math.log10((double) number_of_doc / show_in_how_many_doc);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Term term1 = (Term) o;
        return Objects.equals(word, term1.getWord());
    }

    @Override
    public int hashCode() {
        return Objects.hash(word);
    }

    public String getWord() {
        return word;
    }
    public double getIdf() {
        return idf;
    }
}


