package com.anttu.password;

/**
 * 描述
 *
 * @ClassName：EncryptionException
 * @Description：异常
 * @Auther：Anttu
 * @Date：25/8/2019 02:22
 */
public class EncryptionException extends Exception
{

    private static final long serialVersionUID = 1L;

    public EncryptionException()
    {
    }

    public EncryptionException(String detailMessage)
    {
        super(detailMessage);
    }

    public EncryptionException(Throwable throwable)
    {
        super(throwable);
    }

    public EncryptionException(String detailMessage, Throwable throwable)
    {
        super(detailMessage, throwable);
    }
}
