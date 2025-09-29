# 📖 Project Guide

Hey there! 🙋‍♂️
I built this project to practice some concepts in **Text Processing** and **Information Retrieval**.
The main job of this program is to process a collection of documents and do the following:

- **Tokenization**: Split text into words (terms)
- **Stemming**: Reduce words to their root form using Snowball Stemmer
- **TF and IDF**: Calculate Term Frequency (TF), Inverse Document Frequency (IDF), and TF-IDF for each word
- **Search**: Look up a single _term_ or perform a full _query search_
- **Cosine Similarity**: Rank documents by their similarity to a query
- **Output reports**: View results in the console or save them to an Excel file

---

## ⚙️ How to Run

1. Make sure you have Java 17 (or later) installed.
2. Clone the repository and go into the project directory.
3. Build the project with:

```bash
mvn clean install
```

4. Run the program:

```bash
java -jar target/YourProjectName.jar
```

---

## 🖥️ How to Use

When you start the program:

1. It first asks if you want to save results into an **Excel file**.

   - `y` → results will be saved in `output.xlsx`
   - `n` → results will only be shown in the console

2. Then you enter the main loop, where you have three modes:

   - `b` → exit program
   - `t` → search for a **term**
   - `q` → search with a **query** (multiple words)

---

### 🔎 Term Search (`t`)

If you choose `t`, you can type a single word.
The program will stem it and show:

- Which documents contain the word
- Its TF and TF-IDF values
- The IDF of the term

📌 Example:

```
(b,q,t)Enter Term!
>> t
(b,q,t)Enter Term!
>> airplane
```

Output:

```
Term: airplan
Document                           | TF         | TF-IDF
=================================================================
I.12                               | 0.004000   | 0.014234
I.53                               | 0.002000   | 0.007117
...
IDF: 3.562 | Number Of Result: 2
```

---

### 🧮 Query Search (`q`)

If you choose `q`, you can type a full query with multiple words.
The program calculates **Cosine Similarity** between your query and each document, then ranks the top 20 results.

📌 Example:

```
(b,q,t)Enter Query!
>> flight safety system
```

Output:

```
1) Document (I.35) Cosine Similarity -> 0.642
2) Document (I.12) Cosine Similarity -> 0.515
3) Document (I.77) Cosine Similarity -> 0.498
...
```

---

## 📊 Excel Output

If you choose to save results (`y`), an **`output.xlsx`** file will be created.
This file contains the TF-IDF value of each term across all documents — useful for further analysis.

---

## ✨ Extra Features

- Console colors for better readability
- Small animations during processing (just for fun 😊)
- Summary report showing the number of words and terms across the dataset

---

## 📝 Note

Dataset used in this project:

```
src/main/resources/documents/cran.all.1400.txt
```

This dataset includes **1400 documents** from the Cranfield Collection.
