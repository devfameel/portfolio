package com.fameel.portfolio;

import java.security.SecureRandom;
import java.util.Base64;

public class GenerateToken {

    public static  void main(String []args){
        byte[] key = new byte[32];

        new SecureRandom().nextBytes(key);

        String  secretKey = Base64.getEncoder()
                .encodeToString(key);

        System.out.println("secret key = " + secretKey);
    }
}
