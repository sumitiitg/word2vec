import java.util.Random;

public class Word2Vec {

    public static final int EMBED_DIM = 50;
    public static final float LR = (float) 0.1;
    public static final int CONTEXT_SIZE = 3;
    private Matrix h, z, dldz, dldw_out, dldh, dldw_in, dldw_outScaled, w_out_tmp;
    private Matrix dldw_outScaledNeg, dldw_inScaled, dldw_inScaledNeg, w_in_tmp;
//    static float mult(float[][] mat1, float[][] mat2, int row, int col)
//    {
//        float ret = 0;
//        for (int mat1Col = 0; mat1Col < mat1[0].length ; mat1Col++)
//        {
//            ret += mat1[row][mat1Col] * mat2[mat1Col][col];
//        }
//        return ret;
//    }
//
//    static float[][] matAdd(float[][] mat1, float[][] mat2)
//    {
//        float[][] ret = new float[mat1.length][mat1[0].length];
//        for (int i = 0 ; i < mat1.length ; i++)
//        {
//            for (int j = 0 ; j < mat2.length ; j++)
//                ret[i][j] = mat1[i][j] + mat2[i][j];
//        }
//        return ret;
//    }
//
//    static float[][] matSubtract(float[][] mat1, float[][] mat2)
//    {
//        float[][] negMat2= matScale(mat2, (float)-1);
//        float[][] ret = matAdd(mat1, negMat2);
//        return ret;
//    }
//    static float[][] matScale(float[][] mat, float scaleBy)
//    {
//        float[][] ret = new float[mat.length][mat[0].length];
//        for (int i = 0 ; i < mat.length ; i++)
//        {
//            for (int j = 0 ; j < mat[0].length ; j++)
//            {
//                ret[i][j] = mat[i][j] * scaleBy;
//            }
//        }
//        return ret;
//    }
//    static float[][] matMult(float[][] mat1, float[][] mat2) throws MatrixOpException
//    {
//        if (mat1[0].length != mat2.length)
//            throw new MatrixOpException();
//        float[][] ret = new float[mat1.length][mat2[0].length];
//        for (int i = 0 ; i < mat1.length ; i++)
//        {
//            for (int j = 0 ; j < mat2[0].length ; j++)
//            {
//              ret[i][j] = mult(mat1, mat2, i, j);
//            }
//        }
//        return ret;
//    }
//
//    static void matCopy(float[][] dest, float[][] src)
//    {
//        for (int i = 0 ; i < src.length ; i++)
//        {
//            for (int j = 0 ; j < src[0].length ; j++)
//                dest[i][j] = src[i][j];
//        }
//    }

    void train(Matrix x, double[] y, Matrix w_in, Matrix w_out) throws MatrixOpException
    {
        int wordIdx = -1;
        //float[][] h = matMult(x, w_in);
        //if (h == null)
            h = x.multiply(w_in);
        //else
            //x.multiply(w_in, h);

        //if (z == null)
            z = h.multiply(w_out);
        //else
          //  h.multiply(w_out, z);

        double[] probs = new double[y.length];
        double sumProbs = 0;

        for (int i = 0 ; i < y.length ; i++)
        {
            double tmp = Math.exp(z.get(0, i));
            sumProbs += tmp;
        }

        for (int i = 0 ; i < y.length; i++)
        {
            probs[i] = Math.exp(z.get(0, i)) / sumProbs;
            if (Double.isNaN((probs[i])))
                System.out.println("Gone Bad");
        }

        for (int i = 0 ; i < y.length; i++)
            if (y[i] == 1) {
                wordIdx = i;
                break;
            }
        double loss = -Math.log(probs[wordIdx]);

        /* Next we take the derivatives of the loss w.r.t each z */
        //if (dldz == null)
            dldz = new Matrix(new double[1][y.length]);

        for (int i = 0 ; i < y.length; i++)
        {
            if (y[i] == 1)
                dldz.set(0, i,probs[i] - 1);
            else
                dldz.set(0, i, probs[i]);
        }

        //if (dldw_out == null)
            dldw_out = new Matrix(new double[EMBED_DIM][y.length] );

        // Since z is itself a function of the w_out matrix, we need the derivative matrix wrt w_out
        //The idea is that the w_out will be adjusted to decrease the loss
        // By a series of simplications we can establish the fact that
        // dldw_out[i, j] = h[0,i] * (probs[j] - y[j])
        for (int i = 0 ; i < EMBED_DIM; i++)
        {
            for (int j = 0 ; j < y.length ; j++)
            {
                dldw_out.set(i, j, h.get(0, i) * (probs[j] - y[j]));
            }
        }

        // now we want to find out how the loss is impacted with the input
        // weights.
        // We know that h[0][0] = W_in[1, 0]
        // and h[0, 1] = W_in[1, 1]
        // This so because our input vector x has 1 only at 1st position (0 based index)
        // We want to find first dl/dh0 and dl/dh1
        // But to find dl/dh, we need the z also to apply the chain rule
        // dl/dhi = sum (dl/dz_j * dz_j/dhi)
        // Each of the z is a function of h in the following way
        // z[0][0] = h[0][0] * w_out[0][0] + h[0][1] * w_out[1,0]...
        // z[0][1] = h[0][0] * w_out[0][1] + h[0][1] * w_out[1, 1] and so on
        // When we take the derivative of the above w.r.t h[0][0] it
        // simply becomes the respective w_out which have h[0][0]  as a multiplier
        // the rest terms will simply be 0 since they do not depend on h[0][0] and
        // their derivative will be 0.
        // for instance dz[0][0]/dh[0,0] = w_out[0][0] and so on

       // if (dldh == null)
            dldh = new Matrix (new double[1][EMBED_DIM]);

        for (int i = 0 ; i < EMBED_DIM ; i++)
        {
            double s = 0;
            for (int j = 0 ; j < y.length ; j++)
            {
                s = s + dldz.get(0,j) * w_out.get(i, j);
            }
            dldh.set(0, i, s);
        }


        // Finally we will find dl/dw_in.
        // But we know that h0 is the same as w_in[0][0]
        // and h1 is the same as w_in[0][1]
        // For the others, there is no contribution of w_in to
        // h and therefore no contribution to loss

       // if (dldw_in == null)
            dldw_in = new Matrix(new double[y.length][EMBED_DIM]);

        for (int i = 0 ; i < y.length ; i++) {
            for (int j = 0; j < EMBED_DIM; j++) {
                if (x.get(0, 1) == 1)
                    dldw_in.set(i, j, dldh.get(0, j));
            }
        }

       //if (dldw_outScaled == null)
            dldw_outScaled = dldw_out.scale(LR);
        //else
          //  dldw_out.scale(LR, dldw_outScaled);

        //if (dldw_outScaledNeg == null)
            dldw_outScaledNeg = dldw_outScaled.scale(-1);
        //else
          //  dldw_outScaled.scale(-1, dldw_outScaledNeg);

        //if (w_out_tmp == null )
            w_out_tmp = w_out.add(dldw_outScaledNeg);
        //else
          //  w_out.add(dldw_outScaledNeg, w_out_tmp);

       // if (dldw_inScaled == null)
            dldw_inScaled = dldw_in.scale(LR);
        //else
          //  dldw_in.scale(LR, dldw_inScaled);

        //if (dldw_inScaledNeg == null)
            dldw_inScaledNeg = dldw_inScaled.scale(-1);
        //else
          //  dldw_inScaled.scale(-1, dldw_inScaledNeg);

        //if (w_in_tmp == null )
            w_in_tmp = w_in.add(dldw_inScaledNeg);
        //else
          //  w_in.add(dldw_inScaledNeg, w_in_tmp);

        w_out.copySelf(w_out_tmp);
        //matCopy(w_out, w_out_tmp);

        w_in.copySelf(w_in_tmp);
        //matCopy(w_in, w_in_tmp);
    }


    public void learn() throws MatrixOpException
    {
        Tokenizer t = new Tokenizer();
        t.tokenize("C:\\Users\\sumit\\Downloads\\pg408.txt");
        PairGenerator pg = new PairGenerator(t, CONTEXT_SIZE);
        int vocabLen = t.getVocabLength();
        double[][] w_in_arr = new double[vocabLen][EMBED_DIM];
        double[][] w_out_arr = new double[EMBED_DIM][vocabLen];
        double[][] x_arr  = new double[1][vocabLen];
        double[] y = new double[vocabLen];

        Random r = new Random();
        // We will test out with the example we have in chatgpt
        // then open up for the other cases
//        w_in_arr[0][0] = 0.2;
//        w_in_arr[0][1] = 0.1;
//        w_in_arr[1][0] = 0.4;
//        w_in_arr[1][1] = -0.2;
//        w_in_arr[2][0] = -0.3;
//        w_in_arr[2][1] = 0.5;

        for (int i = 0 ; i < vocabLen ; i++) {
            for (int j = 0; j < EMBED_DIM; j++) {
                w_in_arr[i][j] = r.nextFloat();
                //w_in_arr[i][1] = r.nextFloat();
                w_out_arr[j][i] = r.nextFloat();
                //w_out_arr[1][i] = r.nextFloat();
            }
        }

        Matrix w_in = new Matrix (w_in_arr);
        Matrix w_in_prev = new Matrix( new double[w_in_arr.length][w_in_arr[0].length]);

        Matrix w_out = new Matrix(w_out_arr);
        Matrix x = new Matrix(x_arr);

        int[] pair = null;
        int pairNo = 0;
        while ((pair = pg.getNextPair()) != null) {
            x.set(0, pair[0], 1);
            //x[0][first] = 1;
            y[pair[1]] = 1;
            train(x, y, w_in, w_out);
            x.set(0, pair[0], 0);
            // x[0][first] = 0;
            x.set(0, pair[1], 1);
            //x[0][second] = 1;

            y[pair[1]] = 0;
            y[pair[0]] = 1;
            train(x, y, w_in, w_out);
            y[pair[0]] = 0;
            x.set(0, pair[1], 0);
        }
        /* Let us do one round of learning for the words "There was" */
        try {
            //float[][] tmp =  {{0.1f, 0.2f}, {0.3f, 0.4f}};

//            System.out.println("Array was");
//            for (int i = 0 ; i < vocabLen ; i++)
//            {
//                System.out.println(w_in[i][0]);
//                System.out.println(w_in[i][1]);
//            }
//
//            System.out.println("Mult result");
//            for (int i = 0 ; i < vocabLen ; i++)
//            {
//                System.out.println(h[i][0]);
//                System.out.println(h[i][1]);
//            }

        }
        catch (Exception e)
        {

        }
        int contextSize = 1;

//        for (int i = 0 ; i < 10 ; i++)
//        {
//            System.out.println(r.nextDouble());
//        }

    }
    public static void main(String args[]) throws MatrixOpException
    {
        Word2Vec w2v = new Word2Vec();
        w2v.learn();
       // String sentence = "There was a lion in the jungle";
        //String sentence = "dog drinks milk";
        //String[] vocab = sentence.split(" ");

    }

}

