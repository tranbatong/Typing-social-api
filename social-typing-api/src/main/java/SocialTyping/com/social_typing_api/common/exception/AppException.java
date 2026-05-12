package SocialTyping.com.social_typing_api.common.exception;

public class AppException extends RuntimeException {
    Errorcode errorcode;

    public AppException(Errorcode errorcode){
        super(errorcode.getMessage());
        this.errorcode = errorcode;
    }

    public Errorcode getErrorcode(){
        return errorcode;
    }

    public void setErrorCode( Errorcode errorcode){
        this.errorcode = errorcode;
    }
}
