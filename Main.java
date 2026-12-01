import java.util.Random;

class MatMulException extends Exception
{

}
public class Main {

    public static final int EMBED_DIM = 2;
    public static final float LR = (float) 0.1;
    static float mult(float[][] mat1, float[][] mat2, int row, int col)
    {
        float ret = 0;
        for (int mat1Col = 0; mat1Col < mat1[0].length ; mat1Col++)
        {
            ret += mat1[row][mat1Col] * mat2[mat1Col][col];
        }
        return ret;
    }

    static float[][] matScale(float[][] mat, float scaleBy)
    {
        float[][] ret = new float[mat.length][mat[0].length];
        for (int i = 0 ; i < mat.length ; i++)
        {
            for (int j = 0 ; j < mat[0].length ; j++)
            {
                ret[i][j] = mat[i][j] * scaleBy;
            }
        }
        return ret;
    }
    static float[][] matMult(float[][] mat1, float[][] mat2) throws MatMulException
    {
        if (mat1[0].length != mat2.length)
            throw new MatMulException();
        float[][] ret = new float[mat1.length][mat2[0].length];
        for (int i = 0 ; i < mat1.length ; i++)
        {
            for (int j = 0 ; j < mat2[0].length ; j++)
            {
              ret[i][j] = mult(mat1, mat2, i, j);
            }
        }
        return ret;
    }

    public static void main(String args[])
    {
       // String sentence = "There was a lion in the jungle";
        String sentence = "dog drinks milk";
        String[] vocab = sentence.split(" ");
        float[][] w_in = new float[vocab.length][EMBED_DIM];
        float[][] w_out = new float[EMBED_DIM][vocab.length];
        float[][] x  = new float[1][vocab.length];
        int[] y = new int[vocab.length];

        Random r = new Random();
        // We will test out with the example we have in chatgpt
        // then open up for the other cases
        w_in[0][0] = (float)0.2;
        w_in[0][1] = (float)0.1;
        w_in[1][0] = (float)0.4;
        w_in[1][1] = (float)-0.2;
        w_in[2][0] = (float)-0.3;
        w_in[2][1] = (float)0.5;

//        for (int i = 0 ; i < vocab.length ; i++)
//        {
//            w_in[i][0] = r.nextFloat();
//            w_in[i][1] = r.nextFloat();
//            w_out[0][i] = r.nextFloat();
//            w_out[1][i] = r.nextFloat();
//        }

        w_out[0][0] = (float) 0.3;
        w_out[0][1] = (float) -0.1;
        w_out[0][2] = (float) 0.2;

        w_out[1][0] = (float) 0.1;
        w_out[1][1] = (float) 0.4;
        w_out[1][2] = (float) -0.2;

        x[0][1] = 1;
        y[0] = 1;
        /* Let us do one round of learning for the words "There was" */
        try {
            //float[][] tmp =  {{0.1f, 0.2f}, {0.3f, 0.4f}};
            float[][] h = matMult(x, w_in);

            float[][] z = matMult(h, w_out);

            float[] probs = new float[vocab.length];
            float sumProbs = 0;
            float[][] softMax = new float[1][vocab.length];

            for (int i = 0 ; i < vocab.length ; i++)
            {
                float tmp = (float)Math.exp(z[0][i]);
                sumProbs += tmp;
            }

            for (int i = 0 ; i < vocab.length; i++)
            {
                probs[i] = (float)Math.exp(z[0][i]) / sumProbs;
            }

            //for (int i = 0 ; i < vocab.length ; i++)
            //{
              //  softMax[0][i] = probs[i] / sumProbs;
            //}

            float loss = (float)-Math.log(probs[0]);

            /* Next we take the derivatives of the loss w.r.t each z */
            float[][] dldz = new float[1][vocab.length];
            for (int i = 0 ; i < vocab.length; i++)
            {
                if (y[i] == 1)
                    dldz[0][i] = probs[i] - 1;
                else
                    dldz[0][i] = probs[i];
            }

            float[][] dldw_out = new float[EMBED_DIM][vocab.length];

            // Since z is itself a function of the w_out matrix, we need the derivative matrix wrt w_out
            //The idea is that the w_out will be adjusted to decrease the loss
            // By a series of simplications we can establish the fact that
            // dldw_out[i, j] = h[0,i] * (probs[j] - y[j])
            for (int i = 0 ; i < EMBED_DIM; i++)
            {
                for (int j = 0 ; j < vocab.length ; j++)
                {
                    dldw_out[i][j] = h[0][i] * (probs[j] - y[j]);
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

            float[][] dldh = new float[1][EMBED_DIM];
            for (int i = 0 ; i < EMBED_DIM ; i++)
            {
                float s = 0;
                for (int j = 0 ; j < vocab.length ; j++)
                {
                    s = s + dldz[0][j] * w_out[i][j];
                }
                dldh[0][i] = s;
            }


            // Finally we will find dl/dw_in.
            // But we know that h0 is the same as w_in[0][0]
            // and h1 is the same as w_in[0][1]
            // For the others, there is no contribution of w_in to
            // h and therefore no contribution to loss

            float[][] dldw_in = new float[vocab.length][EMBED_DIM];

            for (int i = 0 ; i < vocab.length ; i++) {
                for (int j = 0; j < EMBED_DIM; j++) {
                    if (x[0][i] == 1)
                        dldw_in[i][j] = dldh[0][j];
                }
            }


//            System.out.println("Array was");
//            for (int i = 0 ; i < vocab.length ; i++)
//            {
//                System.out.println(w_in[i][0]);
//                System.out.println(w_in[i][1]);
//            }
//
//            System.out.println("Mult result");
//            for (int i = 0 ; i < vocab.length ; i++)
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
}

