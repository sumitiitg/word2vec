public class Matrix {

    double[][] data;
   // int[][] intData;

    public Matrix(double[][] data)
    {
        this.data = new double[data.length][data[0].length];
        for (int i = 0 ; i < data.length ; i++)
            System.arraycopy(data[i], 0, this.data[i], 0, data[0].length);
    }

//    public Matrix(float[] data, int rows, int cols)
//    {
//        floatData = new float[rows][cols];
//        for (int i = 0 ; i < rows ; i++)
//        {
//            System.arraycopy(data, i * cols, floatData[i], 0, cols);
//        }
//    }

    public double[][] getData()
    {
        return data;
    }

    private double mult(double[][] mat1, double[][] mat2, int row, int col)
    {
        double ret = 0;
        for (int mat1Col = 0; mat1Col < mat1[0].length ; mat1Col++)
        {
            ret += mat1[row][mat1Col] * mat2[mat1Col][col];
        }
        return ret;
    }

    public Matrix multiply (Matrix other, Matrix result) throws MatrixOpException
    {
        double[][] otherData = other.getData();
        if (data[0].length != otherData.length)
            throw new MatrixOpException();

        double[][] ret;
        if (result == null)
            ret = new double[data.length][otherData[0].length];
        else
            ret = result.getData();
        for (int i = 0 ; i < data.length ; i++)
        {
            for (int j = 0 ; j < otherData[0].length ; j++)
            {
                ret[i][j] = mult(data, otherData, i, j);
            }
        }
        if (result == null)
            return new Matrix(ret);
        else
        {
            result.setData(ret);
            return result;
        }
    }
    public Matrix multiply(Matrix other) throws MatrixOpException
    {
        return multiply(other, null);
    }

    public Matrix add(Matrix other, Matrix result) throws MatrixOpException
    {
        if (this.data.length != other.getData().length)
            throw new MatrixOpException();
        if (this.data[0].length != other.getData()[0].length)
            throw new MatrixOpException();

        double[][] ret;
        double[][] otherData = other.getData();

        if (result == null)
            ret = new double[data.length][data[0].length];
        else
            ret = result.getData();

        for (int i = 0 ; i < data.length ; i++)
        {
            for (int j = 0 ; j < data[0].length ; j++)
                ret[i][j] = data[i][j] + otherData[i][j];
        }
        if (result != null) {
            result.setData(ret);
            return result;
        }
        return new Matrix(ret);
    }
    public Matrix add(Matrix other) throws MatrixOpException
    {
        return add(other, null);
    }

    public Matrix scale (double scaleBy, Matrix result)
    {
        double[][] ret;
        if (result == null)
            ret = new double[data.length][data[0].length];
        else
            ret = result.getData();

        for (int i = 0 ; i < data.length ; i++)
        {
            for (int j = 0 ; j < data[0].length ; j++)
                ret[i][j] = data[i][j] * scaleBy;
        }
        if (result == null)
            return new Matrix(ret);
        else
            return result;
    }
    public Matrix scale(double scaleBy)
    {
        return scale(scaleBy, null);
    }


    public void set(int row, int col, double val)
    {
        data[row][col] = val;
    }

    public double get (int row, int col)
    {
        return data[row][col];
    }

    public void copySelf(Matrix other)
    {
        for (int i = 0 ; i < data.length; i++)
        {
            System.arraycopy(other.getData()[i], 0, data[i], 0, data[i].length);
        }
    }

    public Matrix oneHotPick(Matrix other) throws MatrixOpException
    {
        if (data.length > 0 || data[0].length != other.getData().length)
            throw new MatrixOpException();
        return null;
    }

    public void setData(double[][] d)
    {
        this.data = d;
    }
    @Override
    public String toString()
    {
        StringBuilder sb = new StringBuilder();

        for (int i = 0 ; i < data.length ; i++)
        {
            sb.append(" | ");
            for (int j = 0 ; j < data[0].length ; j++)
            {
                sb.append(data[i][j]);
                if (j < data[0].length - 1) {
                    sb.append(" , ");
                }
            }
            sb.append(" | ");
            sb.append('\n');
        }
        return sb.toString();
    }

    // -- may be constructors for other types also

    public static void main(String args[]) {
        double[][] data = {
                {2, 3, 4},
                {11, 2.6, 5.0},
                {4.5, 3.5, 7.8}
        };

        Matrix m = new Matrix(data);
        System.out.println(m);
    }
}

