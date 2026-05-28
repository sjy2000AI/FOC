/**
 * Author: balance
 * Datetime: 2010-9-6
 * Note:
 */
package com.ruoyi.common.security.utils.iam;


import java.io.IOException;

public class Algorithm {


    /**
     * decrypt sms4 PCS5padding
     *
     * @param in
     * @param key
     * @return
     * @throws IOException
     */
    public static byte[] decryptSMS4PCS5Padding(byte[] in, byte[] key) throws IOException {
        if (in == null || in.length < 16 || key == null || key.length < 16) {
            return new byte[0];
        }

        SMS4 sm4 = new SMS4();
        byte[] out = new byte[in.length];
        int DECRYPT = 0;
        //解密 128bit
        long starttime = System.nanoTime();
        sm4.sms4(in, in.length, key, out, DECRYPT);

        byte[] output = sm4.cutpadding_PCS5(out);
        return output;
    }

    /**
     * @param src
     * @return HEXstring
     */
    public static String bytesToHexString(byte[] src) {
        StringBuilder stringBuilder = new StringBuilder("");
        if (src == null || src.length <= 0) {
            return null;
        }
        for (int i = 0; i < src.length; i++) {
            String hex = Integer.toHexString(src[i] & 0xFF);
            if (hex.length() == 1) {
                hex = '0' + hex;
            }
            stringBuilder.append(hex.toUpperCase());
        }
        return stringBuilder.toString();
    }

    /**
     * encrypt sms4
     *
     * @throws IOException
     */
    public static byte[] encryptSMS4PCS5Padding(byte[] in, byte[] key) throws IOException {
        if (in == null || key == null || key.length < 16) {
            //log.log(Level.SEVERE, "key  cannot less than 16");
            return null;
        }
        SMS4 sm4 = new SMS4();
        byte[] input = sm4.padding_PCS5(in);
        byte[] out = new byte[input.length];
        int ENCRYPT = 1;
        //加密 128bit
        long starttime = System.nanoTime();
        sm4.sms4(input, input.length, key, out, ENCRYPT);
//        log.config("加密1个分组执行时间： " + (System.nanoTime() - starttime) + "ns");
//        log.config("加密结果：");
//        log.config(bytesToHexString(out));
        return out;
    }

}
