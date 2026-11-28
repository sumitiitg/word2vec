import java.util.Random;

class MatMulException extends Exception
{

}
public class Main {

    static float mult(float[][] mat1, float[][] mat2, int row, int col)
    {
        float ret = 0;
        for (int mat1Col = 0; mat1Col < mat1[0].length ; mat1Col++)
        {
            ret += mat1[row][mat1Col] * mat2[mat1Col][col];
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
        String sentence = "There was a lion in the jungle";
        String[] vocab = sentence.split(" ");
        float[][] w_in = new float[vocab.length][2];
        float[][] w_out = new float[2][vocab.length];
        float[][] x  = new float[1][vocab.length];
        int[] y = new int[vocab.length];

        Random r = new Random();

        for (int i = 0 ; i < vocab.length ; i++)
        {
            w_in[i][0] = r.nextFloat();
            w_in[i][1] = r.nextFloat();
            w_out[0][i] = r.nextFloat();
            w_out[1][i] = r.nextFloat();
        }

        x[0][0] = 1;
        y[1] = 1;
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
                probs[i] = (float)Math.exp(z[0][i]);
                sumProbs += probs[i];
            }

            for (int i = 0 ; i < vocab.length ; i++)
            {
                softMax[0][i] = probs[i] / sumProbs;
            }

            float loss = (float)-Math.log(softMax[0][1]);

            /* Next we take the derivatives of the loss w.r.t each z */
            float[][] dldz = new float[1][vocab.length];
            for (int i = 0 ; i < vocab.length; i++)
            {
                if (y[i] == 1)
                    dldz[0][i] = probs[i] - 1;
                else
                    dldz[0][i] = probs[i];
            }

            float[][] dldw_out = new float[2][vocab.length];

            // Since z is itself a function of the w_out matrix, we need the derivative matrix wrt w_out
            //The idea is that the w_out will be adjusted to decrease the loss
            // By a series of simplications we can establish the fact that
            // dldw_out[i, j] = h[0,i] * (probs[j] - y[j])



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

