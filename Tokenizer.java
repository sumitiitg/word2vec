import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
public class Tokenizer {

    public static final int WORD_DELIM = 1;
    public static final int SENTENCE_DELIM = 2;
    HashMap<Character, Integer> delims = new HashMap<>();

    private ArrayList<ArrayList<String>> sentences = new ArrayList<>();
    private HashMap<String, Integer> words = new HashMap<>();
    private ArrayList<String> wordsArr = new ArrayList<String>(); // reverse mapping from id to word
    private int sentenceIdx;
    private int wordIdx;

    private int wordPos;

    private class Delim
    {
        char delim;
        int delimType;
        Delim(char d, int dt)
        {
            delim = d;
            delimType = dt;
        }
    }
    Delim[] dels = {
            new Delim('.', SENTENCE_DELIM),
            new Delim (',', WORD_DELIM),
            new Delim('!', SENTENCE_DELIM),
            new Delim('-', WORD_DELIM),
            new Delim('?', SENTENCE_DELIM),
            new Delim('\'', WORD_DELIM),
            new Delim('"', WORD_DELIM),
            new Delim( ' ', WORD_DELIM),
            new Delim('\r', WORD_DELIM),
            new Delim(';', SENTENCE_DELIM)
    };

    public Tokenizer()
    {
        for (int i = 0 ; i < dels.length; i++)
        {
            delims.put(dels[i].delim, dels[i].delimType);
        }
    }

    public ArrayList<String> getNextSentence()
    {
        if (sentenceIdx >= sentences.size())
            return null;
        return sentences.get(sentenceIdx++);
    }

    public void tokenize(String file)
    {
        ArrayList<String> sentence = new ArrayList<>();
        StringBuilder wordSB = new StringBuilder();
        try {
            int i;
            FileReader fr = new FileReader(file);
            while((i = fr.read()) != -1)
            {
                char ch = (char) i;
                Integer dtype = null;
                String word = null;
                if ((dtype = delims.get(ch) ) == null)
                {
                    wordSB.append(ch);
                }
                else
                {
                    /* a delimiter is found */
                    word = wordSB.toString().trim();
                    wordSB.delete(0, wordSB.length());
                    if (word.length() == 0)
                        continue;
                    word = word.toLowerCase();
                    if (dtype == SENTENCE_DELIM)
                    {
                        sentence.add(word);
                        sentences.add(sentence);
                        sentence = new ArrayList<>();
                    }
                    else if (dtype == WORD_DELIM)
                    {
                        if (ch == '\r')
                            fr.read(); // consume the following \n
                        sentence.add(word);
                    }
                    if (words.get(word) == null)
                    {
                        words.put(word, wordIdx++);
                        wordsArr.add(word);
                    }
                }
            }
        }
        catch (IOException ioe)
        {
            ioe.printStackTrace();
        }
    }

    public int getIdFromWord(String word)
    {
        return words.get(word);
    }

    public String getWordFromId(int id)
    {
        return wordsArr.get(id);
    }

    public int getVocabLength()
    {
        return wordsArr.size();
    }

    public int getNumSentences()
    {
        return sentences.size();
    }
    public static void main(String args[])
    {
        Tokenizer t = new Tokenizer();
        t.tokenize("C:\\Users\\sumit\\OneDrive\\Documents\\story.txt");
        int id = t.getIdFromWord("pray");
        System.out.println(t.getWordFromId(id));
        ArrayList<String> sentence = t.getNextSentence();
        //System.out.println(sentence);
    }

}
