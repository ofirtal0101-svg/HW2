package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
       BufferedReader bufferedreader=new BufferedReader(new FileReader(fileName));
       String line;
       String [] words;
       int counter=0;
       String norm;
        Boolean added=false;
       String[] norWords=new String[MAX_VOCABULARY_SIZE];
       while((line=bufferedreader.readLine())!=null&&counter<MAX_VOCABULARY_SIZE)
       {
        words=line.trim().split("\\s+");
        for (int i=0;i<words.length;i++)
        {   if (counter==MAX_VOCABULARY_SIZE)
                break;
            norm=normalizeWord(words[i]);
            if (norm!=null)
           { 
                added=false;
                for (int j=0;j<counter;j++)
                {
                if (norm.equals(norWords[j]))
                    added=true;
                }
                if (added==false)
                {
                norWords[counter]=norm;
                counter++;
                }
        }

            
        }
       }
       bufferedreader.close();
       String[] fArray=new String[counter];
        for (int i=0;i<counter;i++)
            fArray[i]=norWords[i];
        return fArray;
    }


    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
       BufferedReader bufferedreader=new BufferedReader(new FileReader(fileName));
        String line;
        String[] words;
        int x,y;
        String tempA,tempB;
        int[][] cntArray=new int[vocabulary.length][vocabulary.length];
        while((line=bufferedreader.readLine())!=null)
        {
            words=line.trim().split("\\s+");
            for (int i=0;i<words.length-1;i++)
            {
                tempA=normalizeWord(words[i]);
                tempB=normalizeWord(words[i+1]);
                if (tempA!=null&&tempB!=null)
                {
                    x=findIndex(vocabulary, tempA);
                    y=findIndex(vocabulary, tempB);
                    if (x!=ELEMENT_NOT_FOUND&&y!=ELEMENT_NOT_FOUND)
                    {
                        cntArray[x][y]++;
                    }
                }
            }
        }
        bufferedreader.close();
        return cntArray;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(fileName+VOC_FILE_SUFFIX));
        bufferedWriter.write(mVocabulary.length+" words"+System.lineSeparator());
        for (int i=0;i<mVocabulary.length;i++)
        {
            bufferedWriter.write(i+","+ mVocabulary[i]+System.lineSeparator());
        }
        bufferedWriter.close();
        bufferedWriter=new BufferedWriter(new FileWriter(fileName+COUNTS_FILE_SUFFIX));
        for(int i=0;i<mBigramCounts.length;i++)
        {
            for (int j=0;j<mBigramCounts[i].length;j++)
            {
                if (mBigramCounts[i][j]!=0)
                bufferedWriter.write(i+","+j+":"+mBigramCounts[i][j]+System.lineSeparator());
            }
        }
        bufferedWriter.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        BufferedReader bufferedReader=new BufferedReader(new FileReader(fileName+VOC_FILE_SUFFIX));
        String line;
        String[] words;
        line=bufferedReader.readLine();
        int vocSize=Integer.parseInt(line.split(" ")[0]);
        mVocabulary=new String[vocSize];
        while ((line=bufferedReader.readLine())!=null)
        {
           if (line.trim().isEmpty())
            continue;
            words=line.trim().split(",");
            mVocabulary[Integer.parseInt(words[0])]=words[1];
        }
        bufferedReader.close();
        bufferedReader=new BufferedReader(new FileReader(fileName+COUNTS_FILE_SUFFIX));
        mBigramCounts=new int[vocSize][vocSize];
        while ((line=bufferedReader.readLine())!=null) {
            if (line!=null)
            {
            if (line.trim().isEmpty())
            {
                continue;
            }
            words = line.trim().split("[,:]");
            mBigramCounts[Integer.parseInt(words[0])][Integer.parseInt(words[1])]=Integer.parseInt(words[2]);
        }
        }
        bufferedReader.close();

    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        boolean check=false;
        if (sentence.equals(""))
            return true;
        if(sentence.indexOf(" ")==-1)
        {
            for (int i=0;i<mVocabulary.length;i++)
            {
                if (mVocabulary[i].equals(sentence))
                    check=true;
            }
            return check;
        }
        String[] words=sentence.trim().split(" ");
        for (int i=0;i<(words.length)-1;i++)
        {
            int i1=getWordIndex(words[i]);
            int i2=getWordIndex(words[i+1]);
            if (i1==-1||i2==-1)
                return false;
            else
            {
                if (mBigramCounts[i1][i2]>0)
                    check=true;
                else
                    return false;
            }
        }
    return check;
        }
        




    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
