import java.util.ArrayList;

public class PairGenerator {
    Tokenizer t;
    int contextSize;
    private int wordLoc;
    private int nextWordLoc;
    boolean forward;
    boolean reverse;

    private int strideSize;
    ArrayList<String> sentence;
    private int pairsDone;
    private int sentencesDone;
    private int totalSentences;
    public PairGenerator (Tokenizer tokenizer, int contextSize)
    {
        t = tokenizer;
        this.contextSize = contextSize;
        strideSize = 1;
        wordLoc = 0;
        nextWordLoc = 1;
        forward = true;
        totalSentences = t.getNumSentences();
    }

    public int[] getNextPair()
    {
        if (sentence == null) {
            do {
                sentence = t.getNextSentence();
                if (sentence == null)
                    return null;
                sentencesDone++;
            }
            while (sentence.size() < 2);
            System.out.println("Training for sentence : " + sentence);
            System.out.println("Sentences done : " + sentencesDone + " of " + totalSentences);
            wordLoc = 0;
            strideSize = 1;
            nextWordLoc = wordLoc + strideSize;
          //  forward = true;
            //reverse = false;
        }
        String word1, word2;
        //if (forward) {
        // word1 = sentence.get(wordLoc);
         //.   word2 = sentence.get(nextWordLoc);
        //    forward = false;
          //  reverse = true;
        //}
        //else
        {
            //System.out.println("[ " + wordLoc + ", " + nextWordLoc + " ]");
            word1 = sentence.get(nextWordLoc);
            word2 = sentence.get(wordLoc);
            //reverse = false;
           // forward = true;
            /* can we move forward  ? */
            if (wordLoc + 1 + strideSize < sentence.size()) {
                wordLoc = wordLoc + 1;
                nextWordLoc = wordLoc + strideSize;
            }
            else {
                if (strideSize < contextSize) {
                    strideSize++;
                    wordLoc = 0;
                    if (wordLoc + strideSize < sentence.size())
                        nextWordLoc = wordLoc + strideSize;
                    else {
                        sentence = null;
                        strideSize = 1;
                        wordLoc = 0;
                        nextWordLoc = wordLoc + strideSize;
                    }
                }
                else {
                    sentence = null;
                }
            }
        }
        int [] ret = new int [2];
        ret[0] = t.getIdFromWord(word1);
        ret[1] = t.getIdFromWord(word2);
        return ret;
    }

    public static void main(String args[])
    {
        String filepath = "C:\\Users\\sumit\\OneDrive\\Documents\\story2.txt";
        Tokenizer t = new Tokenizer();
        t.tokenize(filepath);
        PairGenerator pg = new PairGenerator(t, 3);
        int[] pair = pg.getNextPair();
        while (pair != null)
        {
            pair = pg.getNextPair();
        }
    }
}
