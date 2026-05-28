import CryptoJS from 'crypto-js';

// 加密函数
export function encryptData(data) {
    const secretKey = 'wilmar';
    const encrypted = CryptoJS.AES.encrypt(JSON.stringify(data), secretKey).toString();
    return encrypted;
}

// 解密函数
export function decryptData(encryptedData) {
    console.log("密码",encryptedData)
    const secretKey = 'wilmar';
    try {
        const bytes = CryptoJS.AES.decrypt(encryptedData, secretKey);
        const decryptedString = bytes.toString(CryptoJS.enc.Utf8);
        if (!decryptedString) {
            throw new Error("解密失败，可能是密钥错误或数据损坏");
        }
        const decryptedData = JSON.parse(decryptedString);
        return decryptedData;
    } catch (error) {
        console.error('解密过程中出现错误:', error);
        throw error;
    }
}